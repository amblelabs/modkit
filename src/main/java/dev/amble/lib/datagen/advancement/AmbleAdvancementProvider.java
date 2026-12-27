package dev.amble.lib.datagen.advancement;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementCriterion;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.advancement.AdvancementFrame;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class AmbleAdvancementProvider extends FabricAdvancementProvider {

    private final List<Builder> builders = new ArrayList<>();

    public AmbleAdvancementProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(output, registryLookup);
    }

    public Builder create(@Nullable AdvancementEntry parent, String name) {
        Builder result = new Builder(parent, name);
        builders.add(result);
        return result;
    }

    public Builder create(String name) {
        return create(null, name);
    }

    public Builder task(AdvancementEntry parent, String name) {
        return create(parent, name);
    }

    public Builder task(String name) {
        return create(name);
    }

    public Builder challenge(AdvancementEntry parent, String name) {
        return create(parent, name).frame(AdvancementFrame.CHALLENGE);
    }

    public Builder goal(AdvancementEntry parent, String name) {
        return create(parent, name).frame(AdvancementFrame.GOAL);
    }

    @Override
    public void generateAdvancement(RegistryWrapper.WrapperLookup registryLookup, Consumer<AdvancementEntry> consumer) {
        for (Builder builder : builders) {
            consumer.accept(builder.build());
        }
    }

    public class Builder {

        private final Advancement.Builder builder;

        private ItemConvertible item = Items.BARRIER;
        private boolean hidden = false;
        private AdvancementFrame frame = AdvancementFrame.TASK;
        private Identifier background;
        private boolean announce = true;
        private boolean showToast = true;

        private final String name;

        public Builder(@Nullable AdvancementEntry parent, String name) {
            this.builder = Advancement.Builder.create();
            this.name = name;

            if (parent != null)
                this.builder.parent(parent);
        }

        public Builder condition(String name, AdvancementCriterion<?> criterion) {
            this.builder.criterion(name, criterion);
            return this;
        }

        public Builder icon(ItemConvertible item) {
            this.item = item;
            return this;
        }

        public Builder hidden() {
            this.hidden = true;
            return this;
        }

        public Builder frame(AdvancementFrame frame) {
            this.frame = frame;
            return this;
        }

        public Builder background(Identifier background) {
            this.background = background;
            return this;
        }

        public Builder background(String background) {
            return background(Identifier.of(AmbleAdvancementProvider.this.output.getModId(), background));
        }

        public Builder silent() {
            this.announce = false;
            return this;
        }

        public Builder noToast() {
            this.showToast = false;
            return this;
        }

        public AdvancementEntry build() {
            String modId = AmbleAdvancementProvider.this.output.getModId();

            return builder
                    .display(item,
                            Text.translatable("achievement." + modId + ".title." + name),
                            Text.translatable("achievement." + modId + ".description." + name),
                            background, frame, showToast, announce, hidden)
                    .build(Identifier.of(modId, name));
        }
    }
}