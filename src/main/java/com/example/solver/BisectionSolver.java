package com.example.solver;

import java.util.Optional;

import com.example.domain.EquilibriumResult;
import com.example.domain.Market;

public class BisectionSolver implements EquilibirumSolver {

    private static final int MAX_ITERATIONS = 100;
    private static final double TOLERANCE = 0.1;

    @Override
    public Optional<EquilibriumResult> findEquilibrium(
            Market market, double highPrice) {

        double low = 0;
        int iterations = 0;

        // Validate the initial search bound
        if (!Double.isFinite(highPrice) || highPrice < 0) {
            return Optional.empty();
        }

        // Check market conditions at zero price
        double qdLow = market.getQuantityDemandedAt(low);
        double qsLow = market.getQuantitySuppliedAt(low);

        // No nonnegative equilibrium exists
        if (qsLow > qdLow) {
            return Optional.empty();
        }

        // Equilibrium exists at zero price
        if (qsLow == qdLow) {
            return Optional.of(
                    new EquilibriumResult(low, qdLow, qsLow)
            );
        }

        // Prevent doubling zero indefinitely
        if (highPrice == 0) {
            highPrice = 1;
        }

        double qdHigh = market.getQuantityDemandedAt(highPrice);
        double qsHigh = market.getQuantitySuppliedAt(highPrice);

        // Dynamically expand the upper search bound
        while (qdHigh > qsHigh && iterations < MAX_ITERATIONS) {

            highPrice *= 2;

            if (!Double.isFinite(highPrice)) {
                return Optional.empty();
            }

            qdHigh = market.getQuantityDemandedAt(highPrice);
            qsHigh = market.getQuantitySuppliedAt(highPrice);

            iterations++;
        }

        // Verify that a valid upper bound was found
        if (qdHigh > qsHigh) {
            return Optional.empty();
        }

        // Equilibrium exists at the upper bound
        if (qdHigh == qsHigh) {
            return Optional.of(
                    new EquilibriumResult(highPrice, qdHigh, qsHigh)
            );
        }

        // Reset iteration counter for bisection
        iterations = 0;

        // Perform bisection search
        while (iterations < MAX_ITERATIONS) {

            double mid = low + (highPrice - low) / 2;

            double qd = market.getQuantityDemandedAt(mid);
            double qs = market.getQuantitySuppliedAt(mid);

            double difference = Math.abs(qd - qs);

            if (difference < TOLERANCE) {
                return Optional.of(
                        new EquilibriumResult(mid, qd, qs)
                );
            }

            if (qd > qs) {
                low = mid;
            } else {
                highPrice = mid;
            }

            iterations++;
        }

        return Optional.empty();
    }
}