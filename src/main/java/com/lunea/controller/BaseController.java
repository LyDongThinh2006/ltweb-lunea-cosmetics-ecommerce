package com.lunea.controller;

import com.lunea.dto.SessionUserDTO;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.exception.ValidationException;
import com.lunea.util.FlashUtil;
import com.lunea.util.SafeRedirect;
import com.lunea.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

public abstract class BaseController extends HttpServlet {
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        FlashUtil.moveToRequest(request);
        try {
            super.service(request, response);
        } catch (ValidationException failure) {
            request.setAttribute("errors", failure.getErrors());
            response.setStatus(422);
            showForm(request, response);
        } catch (BusinessException failure) {
            FlashUtil.error(request, failure.getMessage());
            response.sendRedirect(SafeRedirect.resolve(request, fallbackPath(request)));
        } catch (NotFoundException failure) {
            response.sendError(404);
        } catch (ForbiddenException failure) {
            response.sendError(403);
        }
    }

    protected void render(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(request, response);
    }

    protected SessionUserDTO currentUser(HttpServletRequest request) {
        return SessionUtil.currentUser(request);
    }

    protected SessionUserDTO requireCustomer(HttpServletRequest request) {
        SessionUserDTO user = currentUser(request);
        if (user == null || !user.isCustomer()) {
            throw new ForbiddenException();
        }
        return user;
    }

    protected SessionUserDTO requireEmployeeRole(HttpServletRequest request, String... allowedRoles) {
        SessionUserDTO user = currentUser(request);
        if (user == null || user.isCustomer() || user.getRole() == null
                || !Set.of(allowedRoles).contains(user.getRole())) {
            throw new ForbiddenException();
        }
        return user;
    }

    protected void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendError(422);
    }

    protected String fallbackPath(HttpServletRequest request) { return "/home"; }
}
