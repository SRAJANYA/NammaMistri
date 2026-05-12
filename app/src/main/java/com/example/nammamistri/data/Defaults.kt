package com.example.nammamistri.data

fun defaultRates(siteId: Long): List<RateEntity> = listOf(
    RateEntity(siteId = siteId, rateKey = "brick", label = "Brick", unit = "piece", value = 9.0),
    RateEntity(siteId = siteId, rateKey = "cement", label = "Cement", unit = "bag", value = 430.0),
    RateEntity(siteId = siteId, rateKey = "sand", label = "Sand", unit = "m3", value = 1700.0),
    RateEntity(siteId = siteId, rateKey = "mason", label = "Mason wage", unit = "day", value = 900.0),
    RateEntity(siteId = siteId, rateKey = "helper", label = "Helper wage", unit = "day", value = 650.0),
    RateEntity(siteId = siteId, rateKey = "transport", label = "Transport", unit = "load", value = 1200.0)
)
