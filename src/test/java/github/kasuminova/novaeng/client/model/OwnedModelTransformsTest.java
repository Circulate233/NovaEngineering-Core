package github.kasuminova.novaeng.client.model;

import com.google.common.collect.ImmutableMap;
import github.kasuminova.novaeng.client.geometry.GeometryGeneration;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraftforge.common.model.TRSRTransformation;
import org.junit.jupiter.api.Test;

import javax.vecmath.Matrix4f;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

class OwnedModelTransformsTest {
    private static Matrix4f matrix() {
        final Matrix4f result = new Matrix4f();
        result.setIdentity();
        result.m03 = .25F;
        return result;
    }

    @Test
    void onlyOwnedMatricesAndMapsShareWithinTheirBakeGeneration() {
        final TRSRTransformation first;
        try (GeometryGeneration ignored = GeometryGeneration.begin()) {
            first = OwnedModelTransforms.create(matrix());
            assertSame(first, OwnedModelTransforms.create(matrix()));
            final Matrix4f returned = first.getMatrix();
            returned.m03 = 97;
            assertEquals(.25F, first.getMatrix().m03);
            final var map = ImmutableMap.of(TransformType.GUI, first);
            assertSame(map, OwnedModelTransforms.share(map));
            assertSame(map, OwnedModelTransforms.share(ImmutableMap.of(TransformType.GUI, first)));
            final Matrix4f callerMatrix = matrix();
            final var external = ImmutableMap.of(TransformType.GUI, new TRSRTransformation(callerMatrix));
            assertSame(external, OwnedModelTransforms.share(external));
            callerMatrix.m03 = 87;
            assertEquals(87, external.get(TransformType.GUI).getMatrix().m03);
        }
        try (GeometryGeneration ignored = GeometryGeneration.begin()) {
            assertNotSame(first, OwnedModelTransforms.create(matrix()));
        }
    }

    @Test
    void exactFloatBitsAreNeverFoldedOrRounded() {
        try (GeometryGeneration ignored = GeometryGeneration.begin()) {
            final Matrix4f negativeZero = matrix();
            negativeZero.m10 = -0F;
            assertNotSame(OwnedModelTransforms.create(matrix()), OwnedModelTransforms.create(negativeZero));
            final Matrix4f a = matrix();
            a.m11 = Float.intBitsToFloat(0x7fc00001);
            final Matrix4f b = matrix();
            b.m11 = Float.intBitsToFloat(0x7fc00002);
            assertNotSame(OwnedModelTransforms.create(a), OwnedModelTransforms.create(b));
            assertEquals(0x7fc00001, Float.floatToRawIntBits(OwnedModelTransforms.create(a).getMatrix().m11));
        }
    }

    @Test
    void headReturnGenerationBoundariesRestoreOnlyTheirOuterScope() {
        GeometryGeneration.begin();
        try {
            final TRSRTransformation outer = OwnedModelTransforms.create(matrix());
            GeometryGeneration.begin();
            assertNotSame(outer, OwnedModelTransforms.create(matrix()));
            GeometryGeneration.endCurrent();
            assertSame(outer, OwnedModelTransforms.create(matrix()));
            GeometryGeneration.endCurrent();
            assertNotSame(outer, OwnedModelTransforms.create(matrix()));
        } finally {
            GeometryGeneration.endCurrent();
        }
    }

}
