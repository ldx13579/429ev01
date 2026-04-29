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
}
