package com.epirate163.minegl.api;

import com.epirate163.minegl.api.transform.*;

public final class Test {

    private static final double TOLERANCE = 1.0e-10;

    private static int testsPassed = 0;

    private Test() {}

    public static void main(String[] args) {
        runTest("Vector3d operations", Test::testVector3d);
        runTest("Affine3d operations", Test::testAffine3d);
        runTest("Numerical inverse checks", Test::testNumericalInverseChecks);
        runTest("InvertibleAffine3d operations", Test::testInvertibleAffine3d);
        //runTest(
        //        "Numerically unstable composition",
        //        Test::testUnstableComposition
        //);
        runTest("UnitQuaternion operations", Test::testUnitQuaternion);

        System.out.println();
        System.out.println(
                "All " + testsPassed + " test groups passed."
        );
    }

    private static void testVector3d() {
        Vector3d first = new Vector3d(1.0, 2.0, 3.0);
        Vector3d second = new Vector3d(4.0, -2.0, 0.5);

        assertVectorApprox(
                new Vector3d(5.0, 0.0, 3.5),
                first.add(second),
                "Vector addition"
        );

        assertVectorApprox(
                new Vector3d(-3.0, 4.0, 2.5),
                first.subtract(second),
                "Vector subtraction"
        );

        assertVectorApprox(
                new Vector3d(2.0, 4.0, 6.0),
                first.multiply(2.0),
                "Scalar multiplication"
        );

        assertApprox(
                1.5,
                first.dot(second),
                "Dot product"
        );

        assertVectorApprox(
                Vector3d.E_Z,
                Vector3d.E_X.cross(Vector3d.E_Y),
                "Cross product"
        );

        Vector3d normalised =
                new Vector3d(3.0, 4.0, 0.0).normalize();

        assertVectorApprox(
                new Vector3d(0.6, 0.8, 0.0),
                normalised,
                "Vector normalisation"
        );

        assertApprox(
                1.0,
                normalised.length(),
                "Normalised vector length"
        );

        assertTrue(
                Vector3d.E_X.isOrthogonalTo(Vector3d.E_Y),
                "Coordinate axes should be orthogonal"
        );

        assertTrue(
                new Vector3d(1.0, 2.0, 3.0).isParallelTo(
                        new Vector3d(-2.0, -4.0, -6.0)
                ),
                "Oppositely directed vectors should be parallel"
        );

        assertTrue(
                Vector3d.areCollinear(
                        Vector3d.ZERO,
                        new Vector3d(1.0, 1.0, 1.0),
                        new Vector3d(2.0, 2.0, 2.0)
                ),
                "Points on the same line should be collinear"
        );

        assertFalse(
                Vector3d.areCollinear(
                        Vector3d.ZERO,
                        Vector3d.E_X,
                        Vector3d.E_Y
                ),
                "Non-collinear points should be rejected"
        );

        assertThrows(
                RuntimeException.class,
                Vector3d.ZERO::normalize,
                "Normalising the zero vector should fail"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Vector3d(Double.NaN, 0.0, 0.0),
                "Non-finite vector components should be rejected"
        );
    }

    private static void testAffine3d() {
        Vector3d point = new Vector3d(1.0, 2.0, 3.0);

        assertVectorApprox(
                point,
                Affine3d.I().applyToPoint(point),
                "Identity should not change a point"
        );

        Affine3d translation =
                Affine3d.translation(5.0, -2.0, 1.0);

        assertVectorApprox(
                new Vector3d(6.0, 0.0, 4.0),
                translation.applyToPoint(point),
                "Translation of point"
        );

        assertVectorApprox(
                point,
                translation.applyToVector(point),
                "Translation should not affect a vector"
        );

        assertVectorApprox(
                new Vector3d(5.0, -2.0, 1.0),
                translation.getTranslationVector(),
                "Translation extraction"
        );

        assertVectorApprox(
                Vector3d.ZERO,
                translation.getLinear().getTranslationVector(),
                "Linear part should have no translation"
        );

        Affine3d scale = Affine3d.scale(2.0, 3.0, 4.0);

        assertVectorApprox(
                new Vector3d(2.0, 6.0, 12.0),
                scale.applyToPoint(point),
                "Non-uniform scaling"
        );

        assertApprox(
                24.0,
                scale.determinant(),
                "Scale determinant"
        );

        Affine3d rotation =
                Affine3d.rotationZ(Math.PI / 2.0);

        assertVectorApprox(
                Vector3d.E_Y,
                rotation.applyToVector(Vector3d.E_X),
                "90-degree rotation around Z"
        );

        /*
         * left.compose(right) means:
         *
         *     apply right first, then apply left.
         */
        AffineTransform3d composition =
                translation.compose(scale);

        assertVectorApprox(
                new Vector3d(7.0, 1.0, 5.0),
                composition.applyToPoint(
                        new Vector3d(1.0, 1.0, 1.0)
                ),
                "Composition order"
        );

        assertApprox(
                5.0,
                translation.get(0, 3),
                "Matrix translation entry"
        );

        assertApprox(
                0.0,
                translation.get(3, 2),
                "Implicit affine matrix entry"
        );

        assertApprox(
                1.0,
                translation.get(3, 3),
                "Homogeneous matrix entry"
        );

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> translation.get(4, 0),
                "Invalid matrix row should be rejected"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Affine3d(
                        Double.POSITIVE_INFINITY, 0.0, 0.0, 0.0,
                        0.0, 1.0, 0.0, 0.0,
                        0.0, 0.0, 1.0, 0.0
                ),
                "Non-finite matrix entries should be rejected"
        );
    }

    private static void testNumericalInverseChecks() {
        Affine3d singular =
                Affine3d.scale(1.0, 1.0, 0.0);

        assertFalse(
                singular.hasNumericalInverse(),
                "Zero scaling should not be invertible"
        );

        /*
         * A uniformly tiny scale is well-conditioned. Its determinant is
         * tiny, but its condition number is 1.
         */
        Affine3d uniformlyTiny =
                Affine3d.scale(1.0e-100);

        assertTrue(
                uniformlyTiny.hasNumericalInverse(),
                "Uniformly tiny scaling should remain well-conditioned"
        );

        /*
         * This matrix is mathematically invertible but has reciprocal
         * condition number around 1e-13, below a 1e-12 threshold.
         */
        Affine3d illConditioned =
                Affine3d.scale(1.0e13, 1.0, 1.0);

        assertFalse(
                illConditioned.hasNumericalInverse(),
                "Ill-conditioned scaling should be rejected"
        );

        assertThrows(
                RuntimeException.class,
                illConditioned::toInvertible,
                "Converting an unstable transform should fail"
        );
    }

    private static void testInvertibleAffine3d() {
        Affine3d transform =
                (Affine3d) Affine3d.translation(5.0, -2.0, 1.0)
                        .compose(
                                Affine3d.scale(2.0, 3.0, 4.0)
                        );

        InvertibleAffine3d invertible =
                transform.toInvertible();

        Vector3d original =
                new Vector3d(2.0, -1.0, 3.0);

        Vector3d transformed =
                invertible.applyToPoint(original);

        Vector3d recovered =
                invertible.inverse().applyToPoint(transformed);

        assertVectorApprox(
                original,
                recovered,
                "Inverse should recover the original point"
        );

        assertTransformApprox(
                invertible,
                invertible.inverse().inverse(),
                "Taking the inverse twice should recover the transform"
        );

        assertTrue(
                invertible.hasNumericalInverse(),
                "Invertible wrapper should always report an inverse"
        );

        InvertibleAffine3d scale =
                Affine3d.scale(2.0, 3.0, 4.0)
                        .toInvertible();

        /*
         * Normals transform by the inverse transpose:
         *
         * diag(2, 3, 4)^(-T) (1, 1, 0)
         *     = (1/2, 1/3, 0).
         *
         * applyToNormal is not assumed to normalise the result.
         */
        assertVectorApprox(
                new Vector3d(0.5, 1.0 / 3.0, 0.0),
                scale.applyToNormal(
                        new Vector3d(1.0, 1.0, 0.0)
                ),
                "Inverse-transpose normal transformation"
        );
    }

    private static void testUnstableComposition() {
        /*
         * Each transform has reciprocal condition number 1e-7 and is
         * accepted individually.
         *
         * Their composition is diag(1e14, 1, 1), whose reciprocal
         * condition number is approximately 1e-14.
         */
        InvertibleAffine3d first =
                InvertibleAffine3d.scale(1.0e7, 1.0, 1.0)
                        ;

        InvertibleAffine3d second =
                InvertibleAffine3d.scale(1.0e7, 1.0, 1.0)
                        ;

        /*
         * This assertion matches the current contract discussed:
         * composing two invertible wrappers throws when their composition
         * no longer satisfies the numerical-stability requirement.
         */
        assertThrows(
                RuntimeException.class,
                () -> first.compose(second),
                "Numerically unstable composition should be rejected"
        );
    }

    private static void testUnitQuaternion() {
        UnitQuaternion quarterTurn =
                new UnitQuaternion(
                        Math.PI / 2.0,
                        Vector3d.E_Z
                );

        Vector3d rotated =
                quarterTurn.applyToVector(Vector3d.E_X);

        assertVectorApprox(
                Vector3d.E_Y,
                rotated,
                "Quaternion should rotate X to Y"
        );

        assertVectorApprox(
                Vector3d.E_Y,
                quarterTurn.applyToPoint(Vector3d.E_X),
                "Quaternion point transformation"
        );

        assertApprox(
                1.0,
                rotated.length(),
                "Quaternion rotation should preserve vector length"
        );

        assertVectorApprox(
                Vector3d.E_X,
                quarterTurn.inverse().applyToVector(rotated),
                "Inverse quaternion should undo rotation"
        );

        AffineTransform3d halfTurn =
                quarterTurn.compose(quarterTurn);

        assertVectorApprox(
                new Vector3d(-1.0, 0.0, 0.0),
                halfTurn.applyToVector(Vector3d.E_X),
                "Quaternion composition"
        );

        assertTransformApprox(
                Affine3d.rotationZ(Math.PI / 2.0),
                quarterTurn,
                "Quaternion and affine rotation matrices should agree"
        );

        assertApprox(
                1.0,
                quarterTurn.determinant(),
                "Quaternion rotation determinant"
        );

        assertVectorApprox(
                Vector3d.ZERO,
                quarterTurn.getTranslationVector(),
                "Quaternion rotation should have no translation"
        );

        assertTrue(
                quarterTurn.hasNumericalInverse(),
                "Unit quaternion should always be invertible"
        );

        /*
         * quarterTurn.compose(translation) applies the translation first
         * and the rotation second.
         */
        AffineTransform3d rotationAfterTranslation =
                quarterTurn.compose(
                        Affine3d.translation(1.0, 0.0, 0.0)
                );

        assertVectorApprox(
                new Vector3d(0.0, 2.0, 0.0),
                rotationAfterTranslation.applyToPoint(
                        Vector3d.E_X
                ),
                "Quaternion-affine composition"
        );

        assertThrows(
                RuntimeException.class,
                () -> new UnitQuaternion(
                        Math.PI / 2.0,
                        Vector3d.ZERO
                ),
                "A rotation axis must be nonzero"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new UnitQuaternion(
                        Double.NaN,
                        Vector3d.E_Z
                ),
                "Rotation angle must be finite"
        );
    }

    private static void runTest(
            String name,
            Runnable test
    ) {
        try {
            test.run();
            testsPassed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable throwable) {
            System.err.println("[FAIL] " + name);
            throw throwable;
        }
    }

    private static void assertTransformApprox(
            AffineTransform3d expected,
            AffineTransform3d actual,
            String message
    ) {
        for (int row = 0; row < 4; row++) {
            for (int column = 0; column < 4; column++) {
                assertApprox(
                        expected.get(row, column),
                        actual.get(row, column),
                        message + " at entry ("
                                + row + ", " + column + ")"
                );
            }
        }
    }

    private static void assertVectorApprox(
            Vector3d expected,
            Vector3d actual,
            String message
    ) {
        if (actual == null) {
            throw new AssertionError(
                    message + ": actual vector was null"
            );
        }

        assertApprox(
                expected.x(),
                actual.x(),
                message + " [x]"
        );

        assertApprox(
                expected.y(),
                actual.y(),
                message + " [y]"
        );

        assertApprox(
                expected.z(),
                actual.z(),
                message + " [z]"
        );
    }

    private static void assertApprox(
            double expected,
            double actual,
            String message
    ) {
        if (!Double.isFinite(expected)
                || !Double.isFinite(actual)) {
            if (Double.doubleToLongBits(expected)
                    != Double.doubleToLongBits(actual)) {
                throw new AssertionError(
                        message
                                + ": expected " + expected
                                + ", but got " + actual
                );
            }

            return;
        }

        double scale = Math.max(
                1.0,
                Math.max(
                        Math.abs(expected),
                        Math.abs(actual)
                )
        );

        double error = Math.abs(expected - actual);

        if (error > TOLERANCE * scale) {
            throw new AssertionError(
                    message
                            + ": expected " + expected
                            + ", but got " + actual
                            + " (error " + error + ")"
            );
        }
    }

    private static void assertTrue(
            boolean condition,
            String message
    ) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(
            boolean condition,
            String message
    ) {
        assertTrue(!condition, message);
    }

    private static void assertThrows(
            Class<? extends Throwable> expectedType,
            Runnable operation,
            String message
    ) {
        try {
            operation.run();
        } catch (Throwable actual) {
            if (expectedType.isInstance(actual)) {
                return;
            }

            throw new AssertionError(
                    message
                            + ": expected "
                            + expectedType.getSimpleName()
                            + ", but got "
                            + actual.getClass().getSimpleName(),
                    actual
            );
        }

        throw new AssertionError(
                message
                        + ": expected "
                        + expectedType.getSimpleName()
                        + ", but no exception was thrown"
        );
    }
}