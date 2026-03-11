package ehacks._6.server.config;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AppCorsFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(AppCorsFilter.class);

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse response = (HttpServletResponse) res;
        HttpServletRequest request = (HttpServletRequest) req;

        String origin = request.getHeader("Origin");
        String[] allowedOrigins = {
                "http://localhost",
                "http://localhost:4200",
                "http://127.0.0.1",
                "http://127.0.0.1:4200",
                "https://localhost",
                "https://localhost:4200",
                "https://ehacks.kurosan.dev",
                "https://ehacks.cs.siue.edu",
                "https://dev.kurosan.dev"
        };

        boolean originAllowed = origin != null && java.util.Arrays.asList(allowedOrigins).contains(origin);

        if (originAllowed) {
            logger.debug("CORS: Allowing origin: {}", origin);
            response.setHeader("Access-Control-Allow-Origin", origin);
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setHeader("Access-Control-Expose-Headers",
                    "Content-Type, Authorization, Set-Cookie, JSESSIONID, X-Judge-Auth");
        } else {
            logger.debug("CORS: Origin not in whitelist: {}", origin == null ? "null" : origin);
        }

        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, PATCH");
        response.setHeader("Access-Control-Max-Age", "3600");
        response.setHeader("Access-Control-Allow-Headers",
                "Content-Type, Authorization, X-Requested-With, Accept, Origin, X-Judge-Auth");
        response.setHeader("Vary", "Origin");

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            logger.debug("CORS: Handling preflight request");
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        chain.doFilter(req, res);
    }

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void destroy() {
    }
}
