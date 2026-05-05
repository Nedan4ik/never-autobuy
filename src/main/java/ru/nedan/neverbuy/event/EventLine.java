package ru.nedan.neverbuy.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.nedan.neverapi.event.api.Event;

@AllArgsConstructor
@Getter
public class EventLine extends Event {
    private final String line;
    private boolean client;
}
