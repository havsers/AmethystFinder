package com.example.amethystfinder;

import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import meteordevelopment.meteorclient.renderer.Renderer;

import java.util.ArrayList;
import java.util.List;

public class AmethystFinderAddon extends MeteorAddon {
    @Override
    public void onInitialize() {
        Modules.get().add(new AmethystFinder());
    }

    @Override
    public String getPackage() {
        return "com.example.amethystfinder";
    }

    public static class AmethystFinder extends Module {
        private final SettingGroup sgGeneral = settings.getDefaultGroup();

        private final Setting<Double> range = sgGeneral.add(new DoubleSetting.Builder()
            .name("range")
            .description("Detection range in blocks.")
            .defaultValue(50)
            .min(5)
            .sliderMax(200)
            .build()
        );

        private final List<BlockPos> foundClusters = new ArrayList<>();

        public AmethystFinder() {
            super(Categories.Render, "amethyst-finder", "Draws tracers to amethyst clusters.");
        }

        @Override
        public void onActivate() {
            foundClusters.clear();
        }

        @Override
        public void onDeactivate() {
            foundClusters.clear();
        }

        private void scanClusters() {
            foundClusters.clear();
            BlockPos playerPos = mc.player.getBlockPos();
            int r = range.get().intValue();

            for (int x = -r; x <= r; x++) {
                for (int y = -r; y <= r; y++) {
                    for (int z = -r; z <= r; z++) {
                        BlockPos pos = playerPos.add(x, y, z);
                        if (mc.world.getBlockState(pos).getBlock() == Blocks.AMETHYST_CLUSTER) {
                            foundClusters.add(pos);
                        }
                    }
                }
            }
        }

        @EventHandler
        private void onRender3D(Render3DEvent event) {
            if (mc.player == null || mc.world == null) return;

            scanClusters();

            Vec3d playerEyePos = mc.player.getCameraPosVec(event.tickDelta);

            for (BlockPos pos : foundClusters) {
                Vec3d blockCenter = new Vec3d(
                    pos.getX() + 0.5,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5
                );

                Renderer.LINES.line(
                    playerEyePos.x, playerEyePos.y, playerEyePos.z,
                    blockCenter.x, blockCenter.y, blockCenter.z,
                    255, 0, 0, 255
                );
            }
        }
    }
}