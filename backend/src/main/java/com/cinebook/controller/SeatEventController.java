package com.cinebook.controller;

import com.cinebook.event.SeatsChanged;
import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
public class SeatEventController {

  record Listener(int show, SseEmitter stream) {}

  private final Set<Listener> listeners = ConcurrentHashMap.newKeySet();

  @GetMapping(value = "/api/public/shows/{id}/events", produces = "text/event-stream")
  public SseEmitter subscribe(@PathVariable int id) throws IOException {
    var stream = new SseEmitter(180000L);
    var listener = new Listener(id, stream);
    listeners.add(listener);
    stream.onCompletion(() -> listeners.remove(listener));
    stream.onTimeout(stream::complete);
    stream.onError(ex -> listeners.remove(listener));
    stream.send("ready");
    return stream;
  }

  // Only invalidate the map once PostgreSQL has committed the new state.
  @TransactionalEventListener
  void changed(SeatsChanged event) {
    for (var l : listeners)
      if (l.show() == event.show()) {
        try {
          l.stream().send("refresh");
        } catch (IOException | IllegalStateException disconnected) {
          listeners.remove(l);
        }
      }
  }
}
