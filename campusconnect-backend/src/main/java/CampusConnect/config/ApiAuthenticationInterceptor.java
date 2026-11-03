
package CampusConnect.config;

import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import CampusConnect.service.AuthSessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class ApiAuthenticationInterceptor implements HandlerInterceptor {

    public static final String USER_ID_ATTRIBUTE = "authenticatedUserId";
    public static final String USER_ROLE_ATTRIBUTE = "authenticatedUserRole";

    private final AuthSessionService authSessionService;

    public ApiAuthenticationInterceptor(AuthSessionService authSessionService) {
        this.authSessionService = authSessionService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        if (HttpMethod.OPTIONS.matches(request.getMethod())
                || isPublicRequest(request)) {
            return true;
        }

        String authorization = request.getHeader("Authorization");

        if (authorization == null || !authorization.startsWith("Bearer ")) {
            response.sendError(
                HttpServletResponse.SC_UNAUTHORIZED,
                "A valid bearer token is required"
            );
            return false;
        }

        AuthSessionService.AuthenticatedUser user =
            authSessionService.authenticate(
                authorization.substring("Bearer ".length()).trim()
            );

        if (user == null) {
            response.sendError(
                HttpServletResponse.SC_UNAUTHORIZED,
                "Session is invalid or expired"
            );
            return false;
        }

        request.setAttribute(USER_ID_ATTRIBUTE, user.userId());
        request.setAttribute(USER_ROLE_ATTRIBUTE, user.role());

        return true;
    }

    private boolean isPublicRequest(HttpServletRequest request) {

        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        if (path.equals("/api/users/signup")
                || path.equals("/api/users/login")) {
            return true;
        }

        return HttpMethod.GET.matches(request.getMethod())
                && (path.equals("/api/events")
                || path.matches("^/api/events/\\d+$"));
    }
}
