package com.library.library_management_system.controller;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class LogTestController {

    private static final Logger logger = LoggerFactory.getLogger(LogTestController.class);

    @GetMapping("/logs")
    public String testLogs() {
        logger.trace("Это TRACE сообщение - самый детальный уровень");
        logger.debug("Это DEBUG сообщение - для отладки");
        logger.info("Это INFO сообщение - обычная информация");
        logger.warn("Это WARN сообщение - предупреждение");
        logger.error("Это ERROR сообщение - ошибка");

        return "Логи отправлены! Проверьте консоль и файл logs/library-management-system.log";
    }
}