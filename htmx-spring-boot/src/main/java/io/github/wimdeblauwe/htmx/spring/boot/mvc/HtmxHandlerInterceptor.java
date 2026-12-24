package io.github.wimdeblauwe.htmx.spring.boot.mvc;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.ResourceHttpRequestHandler;

/**
 * HandlerInterceptor that adds htmx specific headers to the response.
 */
public class HtmxHandlerInterceptor implements HandlerInterceptor {

    private final HtmxHandlerMethodHandler htmxHandlerMethodHandler;

    public HtmxHandlerInterceptor(HtmxHandlerMethodHandler htmxHandlerMethodHandler) {
        this.htmxHandlerMethodHandler = htmxHandlerMethodHandler;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable ModelAndView modelAndView) {
        htmxHandlerMethodHandler.handleMethodArgument(request, response);

        if (modelAndView != null) {
            modelAndView.addObject("htmxRequest", RequestContextUtils.getHtmxRequest(request));
        }
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {

        setVary(response, handler);
        request.setAttribute(RequestContextUtils.HTMX_REQUEST_CONTEXT_ATTRIBUTE, HtmxRequest.fromRequest(request));

        if (handler instanceof HandlerMethod handlerMethod) {
            htmxHandlerMethodHandler.handleMethodAnnotations(handlerMethod.getMethod(), request, response);
        }

        return true;
    }

    /**
     * Tells caches that the response can depend on the HX-Request header. Requests without that header need this
     * too, otherwise a cache answers a later htmx request with the full page it got for a normal one.
     * Static resources are the same for every request.
     */
    private void setVary(HttpServletResponse response, Object handler) {
        if (!(handler instanceof ResourceHttpRequestHandler)) {
            response.addHeader(HttpHeaders.VARY, HtmxRequestHeader.HX_REQUEST.getValue());
        }
    }

}
