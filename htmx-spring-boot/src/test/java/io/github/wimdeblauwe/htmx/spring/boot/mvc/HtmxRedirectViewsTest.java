package io.github.wimdeblauwe.htmx.spring.boot.mvc;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class HtmxRedirectViewsTest {

    @ParameterizedTest
    @CsvSource({
            "false, false, /path",
            "false, true,  /path?attr=value",
            "true,  false, /app/path",
            "true,  true,  /app/path?attr=value"
    })
    void locationAndRedirectUseTheSameArguments(boolean contextRelative, boolean exposeModelAttributes, String expected) throws Exception {
        assertThat(render(new HtmxLocationRedirectView("/path", contextRelative, exposeModelAttributes), "HX-Location")).isEqualTo(expected);
        assertThat(render(new HtmxRedirectView("/path", contextRelative, exposeModelAttributes), "HX-Redirect")).isEqualTo(expected);
    }

    private static @Nullable String render(RedirectView view, String header) throws Exception {
        var request = new MockHttpServletRequest("GET", "/app/start");
        request.setContextPath("/app");
        var response = new MockHttpServletResponse();
        view.render(Map.of("attr", "value"), request, response);
        return response.getHeader(header);
    }

}
