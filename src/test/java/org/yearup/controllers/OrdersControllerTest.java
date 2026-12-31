package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.yearup.models.Order;
import org.yearup.models.OrderLineItem;
import org.yearup.service.OrderService;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrdersControllerTest {

    private OrderService orderService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        orderService = mock(OrderService.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new OrdersController(orderService))
                .build();
    }

    @Test
    void getOrders_shouldReturnTheSignedInUsersOrders() throws Exception {

        Order order = new Order();
        order.setOrderId(6);
        order.setUserId(1);
        order.setDate(LocalDateTime.of(2026, 12, 29, 10, 0));
        order.setShippingAmount(BigDecimal.ZERO);

        when(orderService.getOrders("user")).thenReturn(List.of(order));

        Principal principal = () -> "user";

        // A user ID in the request changes nothing
        mockMvc.perform(get("/orders?userId=2")
                        .principal(principal)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].orderId").value(6))
                .andExpect(jsonPath("$[0].date").value("2026-12-29"));

        verify(orderService).getOrders("user");
        verifyNoMoreInteractions(orderService);
    }

    @Test
    void previewOrder_shouldShowTheTaxWithoutOrdering() throws Exception {

        OrderLineItem item = new OrderLineItem();
        item.setSalesPrice(new BigDecimal("59.99"));
        item.setQuantity(2);

        Order order = new Order();
        order.setLineItems(List.of(item));
        order.setTaxAmount(new BigDecimal("8.70"));

        when(orderService.previewOrder("user")).thenReturn(order);

        Principal principal = () -> "user";

        mockMvc.perform(get("/orders/preview").principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotal").value(119.98))
                .andExpect(jsonPath("$.taxAmount").value(8.70))
                .andExpect(jsonPath("$.total").value(128.68));

        verify(orderService, never()).checkout(any());
    }
}
