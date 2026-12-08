package com.phorest.fruitmachine.service;

import com.phorest.fruitmachine.domain.GameEngine;
import com.phorest.fruitmachine.domain.PayoutCalculator;
import com.phorest.fruitmachine.domain.PrizeEvaluator;
import com.phorest.fruitmachine.domain.SpinAnalyser;
import com.phorest.fruitmachine.domain.SpinGenerator;
import com.phorest.fruitmachine.domain.model.MachineState;
import com.phorest.fruitmachine.domain.model.PrizeType;
import com.phorest.fruitmachine.domain.model.SpinResult;
import com.phorest.fruitmachine.domain.rules.FullHouseRule;
import com.phorest.fruitmachine.domain.rules.JackpotRule;
import com.phorest.fruitmachine.domain.rules.SmallPrizeRule;
import com.phorest.fruitmachine.dto.MachineConfigurationRequest;
import com.phorest.fruitmachine.dto.MachineResponse;
import com.phorest.fruitmachine.dto.SpinResponse;
import com.phorest.fruitmachine.exception.InvalidMachineConfigurationException;
import com.phorest.fruitmachine.exception.OutstandingFreePlaysException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.random.RandomGenerator;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MachineServiceTest {

    private GameEngine gameEngine;
    private MachineService machineService;

    @BeforeEach
    void setUp() {
        gameEngine = mock(GameEngine.class);
        machineService = new MachineService(gameEngine);
    }

    @Test
    void exposesDefaultMachineConfigurationAndState() {
        MachineResponse response = machineService.getMachine();

        assertEquals(4, response.configuration().slotCount());
        assertEquals(List.of("Black", "White", "Green", "Yellow"), response.configuration().colours());
        assertEquals(2, response.configuration().minAdjacentMatches());
        assertEquals(new BigDecimal("1.00"), response.configuration().playCost());
        assertEquals(new BigDecimal("100.00"), response.currentFloat());
        assertEquals(0L, response.remainingFreePlays());
    }

    @Test
    void usesUpdatedMachineStateForConsecutiveSpins() {
        when(gameEngine.play(any(), any())).thenReturn(
                spinResult(new BigDecimal("101.00"), 0L),
                spinResult(new BigDecimal("102.00"), 0L));

        machineService.play();
        machineService.play();

        ArgumentCaptor<MachineState> stateCaptor = ArgumentCaptor.forClass(MachineState.class);
        verify(gameEngine, times(2)).play(any(), stateCaptor.capture());
        assertEquals(List.of(
                new MachineState(new BigDecimal("100.00"), 0L),
                new MachineState(new BigDecimal("101.00"), 0L)), stateCaptor.getAllValues());
        assertEquals(new BigDecimal("102.00"), machineService.getMachine().currentFloat());
    }

    @Test
    void reconfiguresMachineAndResetsFloat() {
        MachineConfigurationRequest request = new MachineConfigurationRequest(
                3,
                List.of("Black", "White", "Green"),
                2,
                new BigDecimal("0.50"),
                new BigDecimal("25.00"));

        MachineResponse response = machineService.configure(request);

        assertEquals(3, response.configuration().slotCount());
        assertEquals(new BigDecimal("0.50"), response.configuration().playCost());
        assertEquals(new BigDecimal("25.00"), response.currentFloat());
        assertEquals(0L, response.remainingFreePlays());
    }

    @Test
    void rejectsReconfigurationWithOutstandingFreePlaysWithoutChangingState() {
        when(gameEngine.play(any(), any())).thenReturn(spinResult(BigDecimal.ZERO, 2L));
        machineService.play();
        MachineResponse stateBeforeReconfiguration = machineService.getMachine();

        assertThrows(OutstandingFreePlaysException.class,
                () -> machineService.configure(validConfigurationRequest()));

        assertEquals(stateBeforeReconfiguration, machineService.getMachine());
    }

    @Test
    void rejectsInvalidConfigurationWithoutChangingState() {
        MachineResponse stateBeforeReconfiguration = machineService.getMachine();
        MachineConfigurationRequest invalidRequest = new MachineConfigurationRequest(
                3,
                List.of("Black", "black", "Green"),
                2,
                new BigDecimal("1.00"),
                BigDecimal.ZERO);

        assertThrows(InvalidMachineConfigurationException.class,
                () -> machineService.configure(invalidRequest));

        assertEquals(stateBeforeReconfiguration, machineService.getMachine());
    }

    @Test
    void preservesStateWhenSpinFails() {
        MachineResponse stateBeforeSpin = machineService.getMachine();
        when(gameEngine.play(any(), any())).thenThrow(new IllegalStateException("Spin failed"));

        assertThrows(IllegalStateException.class, () -> machineService.play());

        assertEquals(stateBeforeSpin, machineService.getMachine());
    }

    @Test
    void serializesConcurrentPaidPlaysAgainstSharedMachineState() throws Exception {
        int playCount = 8;
        MachineService concurrentMachineService = new MachineService(noPrizeGameEngine());
        ExecutorService executor = Executors.newFixedThreadPool(playCount);
        CountDownLatch workersReady = new CountDownLatch(playCount);
        CountDownLatch startSignal = new CountDownLatch(1);

        try {
            List<Future<SpinResponse>> results = IntStream.range(0, playCount)
                    .mapToObj(index -> executor.submit(() -> {
                        workersReady.countDown();
                        if (!startSignal.await(5, TimeUnit.SECONDS)) {
                            throw new TimeoutException("Timed out waiting to start concurrent play");
                        }
                        return concurrentMachineService.play();
                    }))
                    .toList();

            assertTrue(workersReady.await(5, TimeUnit.SECONDS), "Workers did not become ready in time");
            startSignal.countDown();

            for (Future<SpinResponse> result : results) {
                SpinResponse spin = result.get(5, TimeUnit.SECONDS);
                assertEquals(PrizeType.NO_PRIZE, spin.outcome());
                assertFalse(spin.freePlayUsed());
            }

            MachineResponse machine = concurrentMachineService.getMachine();
            assertEquals(new BigDecimal("108.00"), machine.currentFloat());
            assertEquals(0L, machine.remainingFreePlays());
        } finally {
            startSignal.countDown();
            executor.shutdown();
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
            }
        }
    }

    private static MachineConfigurationRequest validConfigurationRequest() {
        return new MachineConfigurationRequest(
                3,
                List.of("Black", "White", "Green"),
                2,
                new BigDecimal("1.00"),
                new BigDecimal("10.00"));
    }

    private static SpinResult spinResult(BigDecimal remainingFloat, long remainingFreePlays) {
        return new SpinResult(
                List.of("Black", "White", "Green", "Yellow"),
                PrizeType.NO_PRIZE,
                false,
                new BigDecimal("1.00"),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                0L,
                remainingFreePlays,
                remainingFloat);
    }

    private static GameEngine noPrizeGameEngine() {
        RandomGenerator random = new RandomGenerator() {
            @Override
            public long nextLong() {
                return 0;
            }

            @Override
            public IntStream ints(long streamSize, int randomNumberOrigin, int randomNumberBound) {
                return IntStream.of(0, 1, 2, 0).limit(streamSize);
            }
        };

        return new GameEngine(
                new SpinGenerator(random),
                new SpinAnalyser(),
                new PrizeEvaluator(List.of(new JackpotRule(), new FullHouseRule(), new SmallPrizeRule())),
                new PayoutCalculator());
    }
}
