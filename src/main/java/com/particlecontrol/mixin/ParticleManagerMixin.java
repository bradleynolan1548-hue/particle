package com.particlecontrol.mixin;

import com.particlecontrol.PCConfig;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Priority 1 = runs before other mods' injections at the same spot, so when this mod cancels and
 * spawns the particle itself, other mods that try to hide particles at the start of this method
 * never get the chance to.
 */
@Mixin(value = ParticleManager.class, priority = 1)
public abstract class ParticleManagerMixin {

    @Shadow
    protected abstract <T extends ParticleEffect> Particle createParticle(T parameters, double x, double y, double z,
                                                                          double velocityX, double velocityY, double velocityZ);

    @Shadow
    public abstract void addParticle(Particle particle);

    @Inject(
            method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void particlecontrol$spawn(ParticleEffect effect, double x, double y, double z,
                                       double velocityX, double velocityY, double velocityZ,
                                       CallbackInfoReturnable<Particle> cir) {
        PCConfig config = PCConfig.get();

        if (!config.allParticles) {
            cir.setReturnValue(null);
            return;
        }

        Identifier identifier = Registries.PARTICLE_TYPE.getId(effect.getType());
        String id = identifier == null ? "unknown" : identifier.toString();

        if (!config.isEnabled(id)) {
            cir.setReturnValue(null);
            return;
        }

        Particle particle = this.createParticle(effect, x, y, z, velocityX, velocityY, velocityZ);
        if (particle != null) {
            particle.scale(config.getScale(id));
            this.addParticle(particle);
        }
        cir.setReturnValue(particle);
    }
}
