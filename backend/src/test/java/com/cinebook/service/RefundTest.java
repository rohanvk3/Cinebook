package com.cinebook.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.cinebook.integration.RazorpayClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class RefundTest {

  @Test
  void verifyAmountsAndStatus() throws Exception {
    var payment =
        new ObjectMapper()
            .createObjectNode()
            .put("id", "pay_a")
            .put("order_id", "order_a")
            .put("amount", 100)
            .put("currency", "INR")
            .put("status", "captured");
    assertTrue(RazorpayClient.matches(payment, "order_a", 100));
    assertFalse(RazorpayClient.matches(payment, "order_b", 100));
    assertFalse(RazorpayClient.matches(payment, "order_a", 99));
    assertFalse(RazorpayClient.matches(payment.put("status", "failed"), "order_a", 100));
  }

  @Test
  void postAndPollWithNoDuplicateAndValidateResponse() {
    var id = UUID.randomUUID();
    var builder = RestClient.builder().baseUrl("https://mock.test");
    var server = MockRestServiceServer.bindTo(builder).build();
    var client = builder.build();
    String json =
        """
        {"id":"rfnd_1","payment_id":"pay_a","amount":40000,"currency":"INR","status":"pending"}
        """;
    server
        .expect(requestTo("https://mock.test/payments/pay_a/refund"))
        .andExpect(method(HttpMethod.POST))
        .andExpect(header("X-Refund-Idempotency", id.toString()))
        .andExpect(jsonPath("$.amount").value(40000))
        .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
    for (String status : List.of("processed", "failed", "processed"))
      server
          .expect(requestTo("https://mock.test/payments/pay_a/refunds/rfnd_1"))
          .andExpect(method(HttpMethod.GET))
          .andRespond(withSuccess(json.replace("pending", status), MediaType.APPLICATION_JSON));
    var pending = RefundService.submit(client, id, "pay_a", 40000, null);
    assertEquals("PENDING", pending.state());
    assertEquals(
        "PROCESSED", RefundService.submit(client, id, "pay_a", 40000, pending.id()).state());
    assertEquals("FAILED", RefundService.submit(client, id, "pay_a", 40000, pending.id()).state());
    assertThrows(
        IllegalStateException.class,
        () -> RefundService.submit(client, id, "pay_a", 100, pending.id()));
    server.verify();
  }
}
