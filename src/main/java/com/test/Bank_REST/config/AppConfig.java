package com.test.Bank_REST.config;

import com.test.Bank_REST.util.MappedDtoAndEntity;
import com.test.Bank_REST.util.MaskingNumberCardDto;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public MaskingNumberCardDto getMaskingNumberCardDto() {
        return new MaskingNumberCardDto();
    }

    @Bean
    public MappedDtoAndEntity getMappedDtoAndEntity(MaskingNumberCardDto maskingNumberCardDto) {
        return new MappedDtoAndEntity(maskingNumberCardDto);
    }

//    @Bean
//    public New getMNew(){
//        return new New() {};
//    }


}
