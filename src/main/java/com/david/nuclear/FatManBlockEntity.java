package com.david.nuclear;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FatManBlockEntity extends BlockEntity implements NamedScreenHandlerFactory, Inventory {
    private final DefaultedList<ItemStack> inventory = DefaultedList.ofSize(1, ItemStack.EMPTY);
    private boolean armed = false;
    private int ticksRemaining = 1200;
    private ServerBossBar bossBar;

    protected final PropertyDelegate propertyDelegate = new PropertyDelegate() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> armed ? 1 : 0;
                case 1 -> ticksRemaining;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) armed = value == 1;
            if (index == 1) ticksRemaining = value;
        }

        @Override
        public int size() {
            return 2;
        }
    };

    public FatManBlockEntity(BlockPos pos, BlockState state) {
        super(NuclearMod.FAT_MAN_BE, pos, state);
    }

    public boolean activateBomb() {
        if (armed) return false;
        ItemStack fuel = inventory.get(0);
        if (!fuel.isEmpty() && fuel.isOf(NuclearMod.PLUTONIUM_FUEL)) {
            fuel.decrement(1);
            armed = true;
            ticksRemaining = 1200;
            markDirty();
            if (world instanceof ServerWorld sw) {
                sw.playSound(null, pos, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.BLOCKS, 2.0f, 0.7f);
            }
            return true;
        }
        return false;
    }

    public static void tick(World world, BlockPos pos, BlockState state, FatManBlockEntity be) {
        if (!(world instanceof ServerWorld serverWorld) || !be.armed) return;

        if (be.bossBar == null) {
            be.bossBar = new ServerBossBar(
                    Text.literal("☢ ТОЛСТЯК АКТИВИРОВАН: 60 сек."),
                    BossBar.Color.RED,
                    BossBar.Style.NOTCHED_12
            );
        }

        Box area = new Box(pos).expand(500);
        List<ServerPlayerEntity> nearbyPlayers = serverWorld.getEntitiesByClass(ServerPlayerEntity.class, area, p -> true);
        be.bossBar.clearPlayers();
        for (ServerPlayerEntity player : nearbyPlayers) {
            be.bossBar.addPlayer(player);
        }

        int seconds = (int) Math.ceil(be.ticksRemaining / 20.0);
        be.bossBar.setName(Text.literal("☢ ДЕТОНАЦИЯ ЧЕРЕЗ: " + seconds + " СЕК."));
        be.bossBar.setPercent(Math.max(0f, be.ticksRemaining / 1200f));

        if (be.ticksRemaining % 20 == 0 && be.ticksRemaining > 0) {
            serverWorld.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_HAT.value(), SoundCategory.BLOCKS, 1.5f, 1.5f);
        }

        be.ticksRemaining--;
        be.markDirty();

        if (be.ticksRemaining <= 0) {
            be.removeBossBar();
            serverWorld.removeBlock(pos, false);
            serverWorld.playSound(null, pos, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.BLOCKS, 16.0f, 0.4f);
            OptimizedExplosionManager.trigger(serverWorld, pos, 260);
        }
    }

    public void removeBossBar() {
        if (bossBar != null) {
            bossBar.clearPlayers();
            bossBar = null;
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(nbt, registries);
        Inventories.writeNbt(nbt, inventory, registries);
        nbt.putBoolean("Armed", armed);
        nbt.putInt("TicksRemaining", ticksRemaining);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.readNbt(nbt, registries);
        Inventories.readNbt(nbt, inventory, registries);
        armed = nbt.getBoolean("Armed");
        ticksRemaining = nbt.getInt("TicksRemaining");
    }

    @Override
    public Text getDisplayName() {
        return Text.literal("Бомба «Толстяк»");
    }

    @Nullable
    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new FatManScreenHandler(syncId, playerInventory, this, this.propertyDelegate);
    }

    @Override
    public int size() { return 1; }
    @Override
    public boolean isEmpty() { return inventory.get(0).isEmpty(); }
    @Override
    public ItemStack getStack(int slot) { return inventory.get(slot); }
    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack res = Inventories.splitStack(inventory, slot, amount);
        if (!res.isEmpty()) markDirty();
        return res;
    }
    @Override
    public ItemStack removeStack(int slot) { return Inventories.removeStack(inventory, slot); }
    @Override
    public void setStack(int slot, ItemStack stack) {
        inventory.set(slot, stack);
        markDirty();
    }
    @Override
    public boolean canPlayerUse(PlayerEntity player) { return true; }
    @Override
    public void clear() { inventory.clear(); }
}
