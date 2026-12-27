package dev.amble.lib.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.amble.lib.AmbleKit;
import net.minecraft.advancement.AdvancementCriterion;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.ApiStatus;

import java.util.Optional;

public class SimpleCriterion extends AbstractCriterion<SimpleCriterion.Conditions> {
    protected final Identifier id;

    protected SimpleCriterion(Identifier id) {
        this.id = id;
    }

    @Override
    public Codec<SimpleCriterion.Conditions> getConditionsCodec() {
        return SimpleCriterion.Conditions.CODEC;
    }

    public Identifier getId() {
        return this.id;
    }

    public void trigger(ServerPlayerEntity player) {
        this.trigger(player, SimpleCriterion.Conditions::requirementsMet);
    }

    /**
     * @return a newly created conditions object
     */
    public Conditions conditions() {
        return new Conditions(Optional.empty());
    }

    /**
     * @return a criterion ready to pass to {@code Advancement.Builder#criterion}
     */
    public AdvancementCriterion<Conditions> advancementCriterion() {
        return this.create(this.conditions());
    }

    public SimpleCriterion register() {
        AmbleKit.LOGGER.info("Registering criterion: {}", this.id);

        Registry.register(Registries.CRITERION, this.id, this);
        return this;
    }

    public static SimpleCriterion create(Identifier id) {
        return new SimpleCriterion(id);
    }

    @ApiStatus.Internal
    public static SimpleCriterion create(String name) {
        return new SimpleCriterion(AmbleKit.id(name));
    }

    public record Conditions(Optional<LootContextPredicate> player) implements AbstractCriterion.Conditions {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.LOOT_CONTEXT_PREDICATE_CODEC.optionalFieldOf("player").forGetter(Conditions::player)
        ).apply(instance, Conditions::new));

        boolean requirementsMet() {
            return true;
        }
    }
}