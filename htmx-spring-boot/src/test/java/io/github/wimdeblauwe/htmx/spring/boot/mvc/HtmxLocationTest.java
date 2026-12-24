package io.github.wimdeblauwe.htmx.spring.boot.mvc;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class HtmxLocationTest {

    @Test
    void pathAloneIsNoContextData() {
        var location = new HtmxLocation("/path");
        location.setValues(Map.of());
        location.setHeaders(Map.of());

        assertThat(location.hasContextData()).isFalse();
    }

    @ParameterizedTest
    @MethodSource("settings")
    void everyOtherSettingIsContextData(Consumer<HtmxLocation> setting) {
        var location = new HtmxLocation("/path");
        setting.accept(location);

        assertThat(location.hasContextData()).isTrue();
    }

    static Stream<Consumer<HtmxLocation>> settings() {
        return Stream.of(
                location -> location.setSource("#button"),
                location -> location.setEvent("click"),
                location -> location.setHandler("handle"),
                location -> location.setTarget("#target"),
                location -> location.setSwap("outerHTML"),
                location -> location.setSelect("#content"),
                location -> location.setValues(Map.of("key", "value")),
                location -> location.setHeaders(Map.of("name", "value")));
    }

}
