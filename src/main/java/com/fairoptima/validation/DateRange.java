package com.fairoptima.validation;

import java.time.LocalDate;

/** Başlangıç ve bitiş tarihi taşıyan istek modellerinin ortak sözleşmesi. */
public interface DateRange {
    LocalDate startDate();

    LocalDate endDate();
}
