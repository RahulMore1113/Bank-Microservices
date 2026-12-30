
package com.rahul.cards.service.impl;

import com.rahul.cards.constants.CardsConstants;
import com.rahul.cards.dto.CardsDto;
import com.rahul.cards.entity.Cards;
import com.rahul.cards.exception.CardAlreadyExistsException;
import com.rahul.cards.exception.ResourceNotFoundException;
import com.rahul.cards.mapper.CardsMapper;
import com.rahul.cards.repo.CardsRepo;
import com.rahul.cards.service.ICardsService;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

@Service
@AllArgsConstructor
@Slf4j
public class CardsServiceImpl implements ICardsService {

    private final CardsRepo cardsRepo;
    private final MeterRegistry meterRegistry;

    @Override
    @Transactional
    public void createCard(String mobileNumber) {

        long startTime = System.nanoTime();

        log.info("Initiating card creation process");

        cardsRepo.findByMobileNumber(mobileNumber)
                .ifPresent(card -> {
                    log.warn("Card creation rejected: card already exists");
                    throw new CardAlreadyExistsException(
                            "Card already registered with given mobileNumber " + mobileNumber);
                });

        log.debug("No existing card found. Proceeding with card creation");

        Cards newCard = createNewCard(mobileNumber);

        log.debug("Saving newly generated card details");

        cardsRepo.save(newCard);

        meterRegistry.counter(
                "cards.operations",
                "operation",
                "created"
        ).increment();

        log.info("Card creation completed successfully. durationMs={}", getDurationMs(startTime));

    }

    private Cards createNewCard(String mobileNumber) {

        log.debug("Generating new card entity");

        return Cards.builder()
                .mobileNumber(mobileNumber)
                .cardNumber(String.valueOf(ThreadLocalRandom.current()
                        .nextLong(100_000_000_000L, 101_000_000_000L)))
                .cardType(CardsConstants.CREDIT_CARD)
                .totalLimit(CardsConstants.NEW_CARD_LIMIT)
                .amountUsed(0)
                .availableAmount(CardsConstants.NEW_CARD_LIMIT)
                .build();

    }

    @Override
    @Transactional(readOnly = true)
    public CardsDto fetchCard(String mobileNumber) {

        long startTime = System.nanoTime();

        log.info("Initiating card details fetch operation");

        Cards card = cardsRepo.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> {
                    log.warn("Card details not found for the requested customer");
                    return new ResourceNotFoundException(
                            "Card", "mobileNumber", mobileNumber);
                });

        log.debug("Card record retrieved successfully. Proceeding with DTO mapping");

        CardsDto cardsDto = CardsMapper.mapToCardsDto(card, new CardsDto());

        log.info("Card details fetched successfully. durationMs={}", getDurationMs(startTime));

        return cardsDto;

    }

    @Override
    @Transactional
    public boolean updateCard(CardsDto cardsDto) {

        long startTime = System.nanoTime();

        log.info("Initiating card details update operation");

        Cards card = cardsRepo.findByCardNumber(cardsDto.getCardNumber())
                .orElseThrow(() -> {
                    log.warn("Card update failed: requested card was not found");
                    return new ResourceNotFoundException(
                            "Card", "cardNumber", cardsDto.getCardNumber());
                });

        log.debug("Existing card record retrieved. Applying requested updates");

        CardsMapper.mapToCards(cardsDto, card);

        cardsRepo.save(card);

        meterRegistry.counter(
                "cards.operations",
                "operation",
                "updated"
        ).increment();

        log.info("Card details updated successfully. durationMs={}", getDurationMs(startTime));

        return true;

    }

    @Override
    @Transactional
    public boolean deleteCard(String mobileNumber) {

        long startTime = System.nanoTime();

        log.info("Initiating card deletion operation");

        Cards card = cardsRepo.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> {
                    log.warn("Card deletion failed: requested card was not found");
                    return new ResourceNotFoundException(
                            "Card", "mobileNumber", mobileNumber);
                });

        log.debug("Card record retrieved. Proceeding with deletion");

        cardsRepo.deleteById(card.getCardId());

        meterRegistry.counter(
                "cards.operations",
                "operation",
                "deleted"
        ).increment();

        log.info("Card deletion completed successfully. durationMs={}", getDurationMs(startTime));

        return true;

    }

    private long getDurationMs(long startTime) {
        return (System.nanoTime() - startTime) / 1_000_000;
    }

}
