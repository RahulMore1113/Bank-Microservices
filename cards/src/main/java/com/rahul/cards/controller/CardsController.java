
package com.rahul.cards.controller;

import com.rahul.cards.constants.CardsConstants;
import com.rahul.cards.dto.CardsDto;
import com.rahul.cards.dto.ErrorResponseDto;
import com.rahul.cards.dto.ResponseDto;
import com.rahul.cards.service.ICardsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "CRUD REST APIs for Cards in EazyBank",
        description = "CRUD REST APIs in EazyBank to CREATE, UPDATE, FETCH AND DELETE card details"
)
@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@AllArgsConstructor
@Validated
@Slf4j
public class CardsController {

    private final ICardsService cardsService;

    @Operation(
            summary = "Create Card REST API",
            description = "REST API to create new Card inside EazyBank"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "HTTP Status CREATED"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDto.class)
                    )
            )
    })
    @PostMapping("/create")
    public ResponseEntity<ResponseDto> createCard(@RequestParam
                                                  @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
                                                  String mobileNumber) {

        long startTime = System.nanoTime();

        log.info("Received request to create card");

        try {
            cardsService.createCard(mobileNumber);

            log.info("Card creation completed successfully. durationMs={}", getDurationMs(startTime));

            return response(
                    HttpStatus.CREATED,
                    CardsConstants.STATUS_201,
                    CardsConstants.MESSAGE_201

            );

        } catch (RuntimeException ex) {
            log.error("Card creation failed. durationMs={}",
                    getDurationMs(startTime), ex);
            throw ex;
        }

    }

    @Operation(
            summary = "Fetch Card Details REST API",
            description = "REST API to fetch card details based on a mobile number"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDto.class)
                    )
            )
    })
    @GetMapping("/fetch")
    public ResponseEntity<CardsDto> fetchCardDetails(@RequestParam
                                                     @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
                                                     String mobileNumber) {

        long startTime = System.nanoTime();

        log.info("Received request to fetch card details");

        try {
            CardsDto cardsDto = cardsService.fetchCard(mobileNumber);

            log.info("Card details fetched successfully. durationMs={}",
                    getDurationMs(startTime));

            log.debug("Card details fetch operation completed");

            return ResponseEntity.ok(cardsDto);

        } catch (RuntimeException ex) {
            log.error("Failed to fetch card details. durationMs={}",
                    getDurationMs(startTime), ex);
            throw ex;
        }

    }

    @Operation(
            summary = "Update Card Details REST API",
            description = "REST API to update card details based on a card number"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "417",
                    description = "Expectation Failed",
                    content = @Content(
                            schema = @Schema(implementation = ResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDto.class)
                    )
            )
    })
    @PutMapping("/update")
    public ResponseEntity<ResponseDto> updateCardDetails(@Valid @RequestBody CardsDto cardsDto) {

        long startTime = System.nanoTime();

        log.info("Received request to update card details");

        try {
            boolean isUpdated = cardsService.updateCard(cardsDto);

            if (isUpdated) {
                log.info("Card details updated successfully. durationMs={}", getDurationMs(startTime));

                return response(
                        HttpStatus.OK,
                        CardsConstants.STATUS_200,
                        CardsConstants.MESSAGE_200
                );

            }

            log.warn("Card details update was not successful. durationMs={}", getDurationMs(startTime));

            return response(
                    HttpStatus.EXPECTATION_FAILED,
                    CardsConstants.STATUS_417,
                    CardsConstants.MESSAGE_417_UPDATE

            );

        } catch (RuntimeException ex) {

            log.error("Card details update failed. durationMs={}", getDurationMs(startTime), ex);
            throw ex;

        }

    }

    @Operation(
            summary = "Delete Card Details REST API",
            description = "REST API to delete Card details based on a mobile number"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "417",
                    description = "Expectation Failed",
                    content = @Content(
                            schema = @Schema(implementation = ResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDto.class)
                    )
            )
    })
    @DeleteMapping("/delete")
    public ResponseEntity<ResponseDto> deleteCardDetails(@RequestParam
                                                         @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
                                                         String mobileNumber) {

        long startTime = System.nanoTime();

        log.info("Received request to delete card details");

        try {
            boolean isDeleted = cardsService.deleteCard(mobileNumber);

            if (isDeleted) {
                log.info("Card details deleted successfully. durationMs={}",
                        getDurationMs(startTime));

                return response(
                        HttpStatus.OK,
                        CardsConstants.STATUS_200,
                        CardsConstants.MESSAGE_200
                );

            }

            log.warn("Card details deletion was not successful. durationMs={}", getDurationMs(startTime));

            return response(
                    HttpStatus.EXPECTATION_FAILED,
                    CardsConstants.STATUS_417,
                    CardsConstants.MESSAGE_417_DELETE

            );

        } catch (RuntimeException ex) {
            log.error("Card details deletion failed. durationMs={}", getDurationMs(startTime), ex);
            throw ex;
        }

    }

    private ResponseEntity<ResponseDto> response(HttpStatus status, String code, String message) {

        log.debug("Preparing API response. status={}, code={}", status, code);

        return ResponseEntity
                .status(status)
                .body(new ResponseDto(code, message));

    }

    private long getDurationMs(long startTime) {
        return (System.nanoTime() - startTime) / 1_000_000;
    }

}
