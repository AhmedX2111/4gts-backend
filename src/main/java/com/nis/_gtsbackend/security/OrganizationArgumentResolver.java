package com.nis._gtsbackend.security;

import com.nis._gtsbackend.entity.Operator;
import com.nis._gtsbackend.exception.UnauthorizedOperatorException;
import com.nis._gtsbackend.repository.OperatorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Resolves controller method parameters annotated with {@link CurrentOrganization}
 * by looking up the operator matching the {@code organization} request header.
 */
@Component
@RequiredArgsConstructor
public class OrganizationArgumentResolver implements HandlerMethodArgumentResolver {

    public static final String ORGANIZATION_HEADER = "organization";

    private final OperatorRepository operatorRepository;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentOrganization.class)
                && Operator.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory) {

        String organizationHeader = webRequest.getHeader(ORGANIZATION_HEADER);
        if (!StringUtils.hasText(organizationHeader)) {
            throw new UnauthorizedOperatorException("Missing required 'organization' header");
        }

        return operatorRepository.findByOrganizationKeyIgnoreCase(organizationHeader.trim())
                .orElseThrow(() -> new UnauthorizedOperatorException(
                        "Unknown organization: '" + organizationHeader.trim() + "'"
                ));
    }
}
