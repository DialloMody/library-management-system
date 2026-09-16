package com.mody.library.configuration;

import com.mody.library.policy.BorrowingPolicy;
import com.mody.library.policy.StandardBorrowingPolicy;
import com.mody.library.repository.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class LibraryConfiguration
{
    @Bean
    public MemberRepository memberRepository()
    {
        return new InMemoryMemberRepository();
    }
    @Bean
    public ReservationRepository reservationRepository()
    {
        return new InMemoryReservationRepository();
    }

    @Bean
    public BookCopyRepository bookCopyRepository()
    {
        return new InMemoryBookCopyRepository();
    }

    @Bean
    public LoanRepository loanRepository()
    {
        return new InMemoryLoanRepository();
    }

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
