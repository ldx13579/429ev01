package com.ie.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class NoGenerator {
    
    public String generateContractNo() {
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        String random = RandomUtil.randomNumbers(6);
        return "HT" + date + random;
    }
    
    public String generateDeclarationNo() {
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        String random = RandomUtil.randomNumbers(8);
        return "BG" + date + random;
    }
    
    public String generateShipmentNo() {
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        String random = RandomUtil.randomNumbers(6);
        return "WL" + date + random;
    }
    
    public String generateReleaseNo() {
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        String random = RandomUtil.randomNumbers(6);
        return "FT" + date + random;
    }
    
    public String generatePaymentNo() {
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        String random = RandomUtil.randomNumbers(6);
        return "SK" + date + random;
    }
    
    public String generateVerifyNo() {
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        String random = RandomUtil.randomNumbers(6);
        return "HX" + date + random;
    }
    
    public String generateInvoiceNo() {
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        String random = RandomUtil.randomNumbers(6);
        return "KP" + date + random;
    }
    
    public String generateTaxRefundNo() {
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        String random = RandomUtil.randomNumbers(6);
        return "TS" + date + random;
    }
    
    public String generateLedgerNo() {
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        String random = RandomUtil.randomNumbers(6);
        return "TZ" + date + random;
    }
    
    public String generateCustomerCode() {
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        String random = RandomUtil.randomNumbers(4);
        return "KH" + date + random;
    }
    
    public String generateSupplierCode() {
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        String random = RandomUtil.randomNumbers(4);
        return "GYS" + date + random;
    }
    
    public String generateForwarderCode() {
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        String random = RandomUtil.randomNumbers(4);
        return "HD" + date + random;
    }
    
    public String generateTransactionNo() {
        String date = DateUtil.format(new Date(), "yyyyMMdd");
        String random = RandomUtil.randomNumbers(6);
        return "JY" + date + random;
    }
}
