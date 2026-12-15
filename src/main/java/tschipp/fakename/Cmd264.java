package tschipp.fakename;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.serialization.MapCodec;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public final class Cmd264 {
    private Cmd264() {
    }

    public static <T extends PermissionSetSupplier> PermissionProviderCheck<T> req(Predicate<CommandSourceStack> test) {
        return new PermissionProviderCheck<>(new Check(test));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static SuggestionProvider<CommandSourceStack> sug(SuggestionProvider<CommandSourceStack> old) {
        return SuggestionProviders.serverOnly((server, ctx, builder) -> {
            Object src = ctx.getSource();
            CommandSourceStack css;
            if (src instanceof CommandSourceStack stack) {
                css = stack;
            } else if (ctx.getSource().entity() instanceof ServerPlayer player) {
                css = player.createCommandSourceStack();
            } else {
                css = server.createCommandSourceStack();
            }
            return old.getSuggestions(((CommandContext) ctx).copyFor(css), builder);
        });
    }

    private record Check(Predicate<CommandSourceStack> test) implements PermissionCheck {
        @Override
        public boolean check(PermissionSet permissions) {
            try {
                return test.test(new CommandSourceStack(CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null, permissions, Component.empty(), null));
            } catch (RuntimeException e) {
                return permissions.hasPermission(Permissions.COMMANDS_GAMEMASTER);
            }
        }

        @Override
        public MapCodec<? extends PermissionCheck> codec() {
            return MapCodec.unit(this);
        }
    }
}
