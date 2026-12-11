package sumdu.edu.ua.travel.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import sumdu.edu.ua.travel.service.BusinessRuleException;
import sumdu.edu.ua.travel.service.NotFoundException;
import sumdu.edu.ua.travel.service.VersionConflictException;

@ControllerAdvice
public class ErrorHandling {

    private static final Logger log = LoggerFactory.getLogger(ErrorHandling.class);

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView accessDenied(AccessDeniedException e, HttpServletRequest req, HttpServletResponse resp) {
        if (req.getUserPrincipal() == null) {
            return new ModelAndView("redirect:/login");
        }
        log.warn("{} {}: access denied for {}", req.getMethod(), req.getRequestURI(), req.getUserPrincipal().getName());
        resp.setStatus(HttpStatus.FORBIDDEN.value());
        return page("error/403", e.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView noResource(NoResourceFoundException e) {
        return page("error/404", "Сторінку не знайдено");
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView notFound(NotFoundException e, HttpServletRequest req) {
        log.warn("{} {}: {}", req.getMethod(), req.getRequestURI(), e.getMessage());
        return page("error/404", e.getMessage());
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView badAddress(Exception e, HttpServletRequest req) {
        log.warn("{} {}: bad parameter", req.getMethod(), req.getRequestURI());
        return page("error/404", "Сторінку не знайдено");
    }

    @ExceptionHandler(VersionConflictException.class)
    public String conflict(VersionConflictException e, RedirectAttributes flash) {
        log.warn("Version conflict on {}", e.getId());
        flash.addFlashAttribute("error", e.getMessage());
        return "redirect:/plans/" + e.getId();
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public String lockConflict(ObjectOptimisticLockingFailureException e, RedirectAttributes flash) {
        log.warn("Optimistic lock failed: {}", e.getMessage());
        flash.addFlashAttribute("error", "Дані змінив хтось інший одночасно з вами. Оновіть сторінку і спробуйте ще раз.");
        return "redirect:/my/plans";
    }

    @ExceptionHandler(BusinessRuleException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ModelAndView rule(BusinessRuleException e) {
        return page("error/400", e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ModelAndView other(Exception e, HttpServletRequest req) {
        log.error("{} {} failed", req.getMethod(), req.getRequestURI(), e);
        return page("error/500", "Щось пішло не так. Спробуйте ще раз трохи пізніше.");
    }

    private static ModelAndView page(String view, String message) {
        ModelAndView mav = new ModelAndView(view);
        mav.addObject("message", message);
        return mav;
    }
}
