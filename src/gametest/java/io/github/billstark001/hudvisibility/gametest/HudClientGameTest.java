package io.github.billstark001.hudvisibility.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.billstark001.hudvisibility.Feature;
import io.github.billstark001.hudvisibility.VisibilityRule;
import io.github.billstark001.hudvisibility.client.HudVisibilityClient;
import io.github.billstark001.hudvisibility.client.Visibility;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.level.levelgen.Heightmap;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

@SuppressWarnings("UnstableApiUsage")
public final class HudClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext test) {
        String artifact = verifyOrigin();
        try (var world = test.worldBuilder().setUseConsistentSettings(true).create()) {
            test.waitFor(mc -> mc.level != null && mc.player != null && mc.player.onGround(), 600);
            test.runOnClient(mc -> {
                require(!Visibility.hudHidden(), "Expected visible HUD before F1");
                mc.options.entityShadows().set(true);
                mc.player.setXRot(-80);
            });
            test.waitTicks(10);
            BufferedImage initial = capture(test, "hud-on");
            float shadow = test.computeOnClient(mc -> checkNames(mc, true));
            test.getInput().pressKey(InputConstants.KEY_F1);
            test.waitFor(mc -> Visibility.hudHidden(), 40);
            BufferedImage hidden = capture(test, "f1-hidden");
            test.runOnClient(mc -> {
                require(checkNames(mc, false) == shadow, "Shadow changed while the name was hidden");
                HudVisibilityClient.config().set(Feature.ENTITY_NAMES, new VisibilityRule(true, true));
                HudVisibilityClient.config().set(Feature.HANDS, new VisibilityRule(true, true));
                require(checkNames(mc, true) == shadow, "Shadow changed after the name was restored");
            });
            BufferedImage restored = capture(test, "f1-keep-hands");
            checkHands(initial, hidden, restored);
            test.getInput().pressKey(InputConstants.KEY_F1);
            test.waitFor(mc -> !Visibility.hudHidden(), 40);
        }
        System.out.println("HUD packaged client PASS " + artifact);
    }

    private static String verifyOrigin() {
        String runtime = SharedConstants.getCurrentVersion().id();
        require(runtime.equals(System.getProperty("hud.test.minecraft")), "Wrong runtime: " + runtime);
        try {
            Path expected = Path.of(System.getProperty("hud.test.jar")).toRealPath();
            var mod = FabricLoader.getInstance().getModContainer("hud_visibility").orElseThrow();
            var paths = mod.getOrigin().getPaths();
            require(paths.size() == 1 && Files.isSameFile(expected, paths.getFirst()), "Wrong Fabric origin: " + paths);
            var location = HudVisibilityClient.class.getProtectionDomain().getCodeSource().getLocation();
            require(Files.isSameFile(expected, Path.of(location.toURI())), "Loaded loose classes: " + location);
            String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(expected)));
            String info = "minecraft=" + runtime + " jar=" + expected.getFileName() + " sha256=" + hash;
            System.out.println("HUD packaged client " + info);
            return info;
        } catch (Exception e) {
            throw new AssertionError("Cannot verify runtime JAR", e);
        }
    }

    private static float checkNames(Minecraft mc, boolean expected) {
        Pig pig = new Pig(EntityTypes.PIG, mc.level);
        // This client-only fixture never receives a server spawn packet.
        pig.setId(12345678);
        pig.setCustomName(Component.literal("HudTest"));
        pig.setCustomNameVisible(true);
        int x = mc.player.getBlockX();
        int z = mc.player.getBlockZ() + 3;
        int y = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        pig.snapTo(x + .5, y, z + .5);
        EntityRenderState state = mc.getEntityRenderDispatcher().extractEntity(pig, 1);
        require((state.nameTag != null) == expected, "Expected name visible=" + expected);
        double distance = mc.getEntityRenderDispatcher().distanceToSqr(pig);
        require(distance > 0 && state.distanceToCameraSq == distance, "Lost the shadow distance");
        mc.getEntityRenderDispatcher().extractShadow(state, mc.level);
        require(!state.shadowPieces.isEmpty(), "Missing shadow near the camera");
        float alpha = state.shadowPieces.getFirst().alpha();
        require(alpha > 0, "Near shadow is transparent");
        System.out.println("HUD name=" + expected + " distanceSq=" + distance + " alpha=" + alpha);
        pig.snapTo(x + .5, y, z + 20.5);
        state = mc.getEntityRenderDispatcher().extractEntity(pig, 1);
        mc.getEntityRenderDispatcher().extractShadow(state, mc.level);
        require(state.distanceToCameraSq > 256 && state.shadowPieces.isEmpty(), "Distant shadow did not fade");
        return alpha;
    }

    private static BufferedImage capture(ClientGameTestContext test, String name) {
        try {
            return ImageIO.read(test.takeScreenshot(name).toFile());
        } catch (IOException e) {
            throw new AssertionError("Cannot read " + name, e);
        }
    }

    // F1 also removes the vignette. Isolate the hand with two HUD-hidden
    // captures first, then compare those pixels with the original hand.
    private static void checkHands(BufferedImage initial, BufferedImage hidden, BufferedImage restored) {
        int changed = 0, matched = 0;
        for (int y = initial.getHeight() / 2; y < initial.getHeight(); y++) {
            for (int x = initial.getWidth() * 3 / 4; x < initial.getWidth(); x++) {
                int a = initial.getRGB(x, y), b = hidden.getRGB(x, y), c = restored.getRGB(x, y);
                if (difference(b, c) > 150) {
                    changed++;
                    if (difference(a, c) < difference(a, b)) matched++;
                }
            }
        }
        System.out.println("HUD hand pixels changed=" + changed + " matched=" + matched);
        require(changed > initial.getWidth() * initial.getHeight() / 100 && matched > changed * 0.9,
            "Expected the original right hand to disappear on F1 and return with hands enabled");
    }

    private static int difference(int a, int b) {
        return Math.abs((a & 255) - (b & 255)) + Math.abs((a >> 8 & 255) - (b >> 8 & 255))
            + Math.abs((a >> 16 & 255) - (b >> 16 & 255));
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
