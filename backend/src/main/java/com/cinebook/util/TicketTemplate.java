package com.cinebook.util;

import java.util.Map;
import org.springframework.web.util.HtmlUtils;

public final class TicketTemplate {

  private TicketTemplate() {}

  private static String escape(Object value) {
    return HtmlUtils.htmlEscape(String.valueOf(value), "UTF-8");
  }

  public static String html(Map<String, Object> t, String date, String food, String tax) {
    String snacks =
        food.isBlank()
            ? ""
            : "<p style=\"margin:20px 0\"><b>Counter pickup</b><br>"
                + escape(food).replace("\n", "<br>")
                + "</p>";
    return """
    <!doctype html>
    <html lang="en"><body style="margin:0;background:#f5f5f8;padding:24px 12px;font:15px/1.5 Arial,sans-serif;color:#181926">
    <div style="max-width:520px;margin:auto;background:white;border-radius:16px;overflow:hidden">
      <div style="background:#1b1c29;padding:22px 26px;color:white;font-size:22px;font-weight:bold">Cine<span style="color:#ff5a74">Book</span></div>
      <div style="padding:24px 26px">
        <div style="color:#107152;font-weight:bold">✓ Booking confirmed</div>
        <h1 style="font-size:25px;margin:8px 0 0">%s</h1>
        <div style="color:#55576b">%s · %s</div>
        <p><strong>%s IST</strong><br>%s, %s</p>
        <div style="background:#fff1f3;padding:16px;border-radius:10px;font-size:17px">
          Screen <b>%s</b> &nbsp; · &nbsp; Seats <b>%s</b>
        </div>
        %s
        <p><strong>Total ₹%s</strong> &nbsp; Includes ₹%s GST</p>
        <div style="border-top:1px dashed #bbbcca;padding-top:16px">Show the attached QR code at entry.</div>
        <p style="font-size:12px;color:#62647a;overflow-wrap:anywhere">Booking ID<br>%s</p>
        <small style="color:#62647a">Demo booking · No actual charge was made.</small>
      </div>
    </div></body></html>
    """
        .formatted(
            escape(t.get("title")),
            escape(t.get("language")),
            escape(t.get("format")),
            escape(date),
            escape(t.get("name")),
            escape(t.get("city")),
            escape(t.get("screen")),
            escape(t.get("seats")),
            snacks,
            escape(t.get("total")),
            escape(tax),
            escape(t.get("id")));
  }
}
