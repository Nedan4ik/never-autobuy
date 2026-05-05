package ru.nedan.neverbuy.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Pair<A, B> {
    private A left;
    private B right;
}
