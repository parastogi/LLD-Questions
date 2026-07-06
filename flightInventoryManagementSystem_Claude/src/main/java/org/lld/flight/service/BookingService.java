package org.lld.flight.service;

import org.lld.flight.dto.BookingReceipt;
import org.lld.flight.dto.BookingRequest;

public interface BookingService {
    BookingReceipt book(BookingRequest request);
}
