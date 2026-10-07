package com.mody.library.configuration;

import com.mody.library.policy.BorrowingPolicy;
import com.mody.library.policy.StandardBorrowingPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class LibraryConfiguration
{
    @Bean
    public BorrowingPolicy policy()
    {
        return new StandardBorrowingPolicy();
    }

    @Bean
    public Clock clock()
    {
        return Clock.systemUTC();
    }
}
