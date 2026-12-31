package com.example.shop.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ExcelRefreshListener {

    private final ExcelExportService excelExportService;

    public ExcelRefreshListener(ExcelExportService excelExportService) {
        this.excelExportService = excelExportService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void refreshExcel(ShopDataChangedEvent event) {

        excelExportService.saveCurrentReport();

    }
}