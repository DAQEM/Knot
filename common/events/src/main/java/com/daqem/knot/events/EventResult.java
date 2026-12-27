package com.daqem.knot.events;

public enum EventResult {
    PASS(false, null),
    INTERRUPT(true, null),
    INTERRUPT_TRUE(true, true),
    INTERRUPT_FALSE(true, false);

    private final boolean interrupts;
    private final Boolean value;

    EventResult(boolean interrupts, Boolean value) {
        this.interrupts = interrupts;
        this.value = value;
    }

    public boolean interrupts() {
        return interrupts;
    }

    public boolean cancelsEvent() {
        return Boolean.FALSE.equals(value);
    }

    public boolean isTrue() {
        return Boolean.TRUE.equals(value);
    }

    public boolean isFalse() {
        return Boolean.FALSE.equals(value);
    }
}
