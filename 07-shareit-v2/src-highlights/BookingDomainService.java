package ru.sparrow.shareit.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.sparrow.shareit.dto.BookingCreateDto;
import ru.sparrow.shareit.dto.BookingResponseDto;
import ru.sparrow.shareit.entity.Booking;
import ru.sparrow.shareit.entity.BookingStatus;
import ru.sparrow.shareit.entity.Item;
import ru.sparrow.shareit.entity.User;
import ru.sparrow.shareit.exception.ItemUnavailableException;
import ru.sparrow.shareit.exception.NotFoundException;
import ru.sparrow.shareit.repository.BookingRepository;
import ru.sparrow.shareit.repository.ItemRepository;
import ru.sparrow.shareit.repository.UserRepository;

/**
 * Доменный сервис управления бронированиями в ShareIt Server.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookingDomainService {

    private final BookingRepository bookingRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    @Transactional
    public BookingResponseDto createBooking(Long bookerId, BookingCreateDto dto) {
        User booker = userRepository.findById(bookerId)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден: " + bookerId));

        Item item = itemRepository.findById(dto.getItemId())
                .orElseThrow(() -> new NotFoundException("Вещь не найдена: " + dto.getItemId()));

        if (item.getOwner().getId().equals(bookerId)) {
            throw new NotFoundException("Владелец не может бронировать собственную вещь");
        }

        if (!item.getAvailable()) {
            throw new ItemUnavailableException("Вещь недоступна для бронирования");
        }

        // Проверка пересечения дат бронирования
        boolean hasOverlap = bookingRepository.existsApprovedOverlappingBookings(
                item.getId(), dto.getStart(), dto.getEnd());
        if (hasOverlap) {
            throw new ItemUnavailableException("Выбранный интервал дат уже занят");
        }

        Booking booking = Booking.builder()
                .item(item)
                .booker(booker)
                .start(dto.getStart())
                .end(dto.getEnd())
                .status(BookingStatus.WAITING)
                .build();

        Booking saved = bookingRepository.save(booking);
        log.info("Создано бронирование id={} со статусом WAITING", saved.getId());

        return BookingResponseDto.fromEntity(saved);
    }
}
