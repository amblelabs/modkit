package dev.amble.lib;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.amble.lib.animation.AnimationTracker;
import dev.amble.lib.client.AmbleKitClient;
import dev.amble.lib.command.PlayAnimationCommand;
import dev.amble.lib.command.SetSkinCommand;
import dev.amble.lib.register.AmbleRegistries;
import dev.amble.lib.skin.SkinTracker;
import dev.amble.lib.util.ServerLifecycleHooks;
import dev.amble.plushies.Plushies;
import dev.amble.plushies.client.PlushiesClient;
import dev.drtheo.scheduler.SchedulerMod;
import mc.duzo.animation.DuzoAnimationMod;
import net.minecraft.util.Identifier;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.IEventBus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(AmbleKit.MOD_ID)
public class AmbleKit {
    public static final String MOD_ID = "amblekit";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Gson GSON = new GsonBuilder().create();

    public AmbleKit() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        Plushies.register(modBus);
        if (FMLEnvironment.dist.isClient()) {
            PlushiesClient.register(modBus);
            AmbleKitClient.register(modBus);
        }
        modBus.addListener(EventPriority.LOWEST, AmbleKit::onEntityAttributeModification);
        modBus.addListener(this::onCommonSetup);
        MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
    }

    public void onInitialize() {
        new SchedulerMod().onInitialize();
        new DuzoAnimationMod().onInitialize();

        AmbleRegistries.getInstance();
        ServerLifecycleHooks.init();
        SkinTracker.init();
        AnimationTracker.init();
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        this.onInitialize();
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        SetSkinCommand.register(event.getDispatcher());
        PlayAnimationCommand.register(event.getDispatcher());
    }

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    private static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            if (!event.has(type, ForgeMod.ENTITY_GRAVITY.get())) {
                event.add(type, ForgeMod.ENTITY_GRAVITY.get());
            }
            if (!event.has(type, ForgeMod.SWIM_SPEED.get())) {
                event.add(type, ForgeMod.SWIM_SPEED.get());
            }
            if (!event.has(type, ForgeMod.NAMETAG_DISTANCE.get())) {
                event.add(type, ForgeMod.NAMETAG_DISTANCE.get());
            }
            if (!event.has(type, ForgeMod.STEP_HEIGHT_ADDITION.get())) {
                event.add(type, ForgeMod.STEP_HEIGHT_ADDITION.get());
            }
        }
    }
}