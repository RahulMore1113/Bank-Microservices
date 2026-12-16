
package com.rahul.cards.service.impl;

import com.rahul.cards.constants.CardsConstants;
import com.rahul.cards.dto.CardsDto;
import com.rahul.cards.entity.Cards;
import com.rahul.cards.exception.CardAlreadyExistsException;
import com.rahul.cards.exception.ResourceNotFoundException;
import com.rahul.cards.mapper.CardsMapper;
import com.rahul.cards.repo.CardsRepo;
import com.rahul.cards.service.ICardsService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

@Service
@AllArgsConstructor
public class CardsServiceImpl implements ICardsService {

    private final CardsRepo cardsRepo;

    @Override
    @Transactional
    public void createCard(String mobileNumber) {

        cardsRepo.findByMobileNumber(mobileNumber)
                .ifPresent(card -> {
                    throw new CardAlreadyExistsException(
                            "Card already registered with given mobileNumber " + mobileNumber);
                });

        cardsRepo.save(createNewCard(mobileNumber));

    }

    private Cards createNewCard(String mobileNumber) {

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
    public CardsDto fetchCard(String mobileNumber) {

        Cards card = cardsRepo.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Card", "mobileNumber", mobileNumber));

        return CardsMapper.mapToCardsDto(card, new CardsDto());

    }

    @Override
    @Transactional
    public boolean updateCard(CardsDto cardsDto) {

        Cards card = cardsRepo.findByCardNumber(cardsDto.getCardNumber())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Card", "cardNumber", cardsDto.getCardNumber()));

        CardsMapper.mapToCards(cardsDto, card);
        cardsRepo.save(card);

        return true;

    }

    @Override
    @Transactional
    public boolean deleteCard(String mobileNumber) {

        Cards card = cardsRepo.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Card", "mobileNumber", mobileNumber));

        cardsRepo.deleteById(card.getCardId());

        return true;

    }
}
