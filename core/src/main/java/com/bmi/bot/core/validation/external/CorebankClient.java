package com.bmi.bot.core.validation.external;

import com.bmi.bot.core.publicapi.entity.CustomerApplication;
import com.bmi.bot.core.validation.spi.ValidationOutcome;

public interface CorebankClient {

    ValidationOutcome inquiryCifByCc(CustomerApplication app, String pan);
}


