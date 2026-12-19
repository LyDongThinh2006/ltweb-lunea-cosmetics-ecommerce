package com.lunea.service;

import com.lunea.dao.OrderDAO;
import com.lunea.dto.OrderDetailDTO;
import com.lunea.dto.OrderSummaryDTO;
import com.lunea.exception.NotFoundException;
import java.util.List;

public class OrderService {
    private final OrderDAO orderDao = new OrderDAO();
    public List<OrderSummaryDTO> listCustomerOrders(long customerId) {
        return orderDao.findCustomerOrders(customerId);
    }

    public OrderDetailDTO customerOrder(long customerId, long orderId) {
        return orderDao.findCustomerOrder(customerId, orderId).orElseThrow(NotFoundException::new);
    }
}
