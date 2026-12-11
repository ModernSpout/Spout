package spout.clientui.command.mixin;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import spout.clientui.command.SpoutcraftCommand;

@Mixin(Commands.class)
public abstract class CommandsMixin {

    @Inject(method = "registerVanillaCommands", at = @At("TAIL"))
    private static void registerSpoutcraftCommand(CommandDispatcher<CommandSourceStack> dispatcher, Commands.CommandSelection commandSelection, CommandBuildContext context, CallbackInfo ci) {
        SpoutcraftCommand.register(dispatcher);
    }

}
