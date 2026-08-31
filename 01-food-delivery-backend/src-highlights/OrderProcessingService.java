package ru.sparrow.foodbackend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ru.sparrow.foodbackend.dto.OrderCreateRequestDto;
import ru.sparrow.foodbackend.dto.OrderResponseDto;
import ru.sparrow.foodbackend.entity.Order;
import ru.sparrow.foodbackend.entity.OrderItem;
import ru.sparrow.foodbackend.entity.OrderStatus;
import ru.sparrow.foodbackend.entity.ProductStock;
import ru.sparrow.foodbackend.exception.InsufficientStockException;
import ru.sparrow.foodbackend.repository.OrderRepository;
import ru.sparrow.foodbackend.repository.ProductStockRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервис обработки и проведения заказов с соблюдением требований ACID.
 * Демонстрирует защиту от гонок данных и атомарность операций.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderProcessingService {

    private final OrderRepository orderRepository;
    private final ProductStockRepository stockRepository;

    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    public OrderResponseDto createAndReserveOrder(Long userId, OrderCreateRequestDto request) {
        log.info("Создание заказа для пользователя id={}", userId);

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        for (var itemDto : request.getItems()) {
            // 1. Пессимистическая блокировка строки остатка товара (FOR UPDATE)
            ProductStock stock = stockRepository.findByDishIdWithLock(itemDto.getDishId())
                    .orElseThrow(() -> new IllegalArgumentException("Блюдо не найдено: " + itemDto.getDishId()));

            // 2. Проверка доступного количества
            if (stock.getAvailableQuantity() < itemDto.getQuantity()) {
                throw new InsufficientStockException(
                        String.format("Недостаточно остатков блюда '%s': запрошено %d, в наличии %d",
                                stock.getDish().getName(), itemDto.getQuantity(), stock.getAvailableQuantity()));
            }

            // 3. Атомарное списание остатков
            stock.setAvailableQuantity(stock.getAvailableQuantity() - itemDto.getQuantity());
            stockRepository.save(stock);

            BigDecimal itemTotal = stock.getDish().getPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            items.add(OrderItem.builder()
                    .dish(stock.getDish())
                    .quantity(itemDto.getQuantity())
                    .priceAtOrder(stock.getDish().getPrice())
                    .build());
        }

        // 4. Формирование и сохранение заказа
        Order order = Order.builder()
                .userId(userId)
                .status(OrderStatus.PENDING_PAYMENT)
                .totalAmount(totalAmount)
                .items(items)
                .createdAt(Instant.now())
                .build();

        items.forEach(item -> item.setOrder(order));
        Order savedOrder = orderRepository.save(order);

        log.info("Заказ id={} успешно создан и остатки зарезервированы", savedOrder.getId());
        return OrderResponseDto.fromEntity(savedOrder);
    }
}
