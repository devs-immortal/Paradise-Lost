package net.id.paradise_lost.block.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Clearable;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class CherineCampfireBlockEntity extends BlockEntity implements Clearable {
    private final NonNullList<ItemStack> itemsBeingCooked;
    private final int[] cookingTimes;
    private final int[] cookingTotalTimes;
    private final RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> matchGetter;

    public CherineCampfireBlockEntity(BlockPos pos, BlockState state) {
        super(ParadiseLostBlockEntityTypes.CHERINE_CAMPFIRE.get(), pos, state);
        itemsBeingCooked = NonNullList.withSize(4, ItemStack.EMPTY);
        cookingTimes = new int[4];
        cookingTotalTimes = new int[4];
        matchGetter = RecipeManager.createCheck(RecipeType.CAMPFIRE_COOKING);
    }

    public static void litServerTick(Level world, BlockPos pos, BlockState state, CherineCampfireBlockEntity campfire) {
        boolean bl = false;

        for (int i = 0; i < campfire.itemsBeingCooked.size(); ++i) {
            ItemStack itemStack = campfire.itemsBeingCooked.get(i);
            if (!itemStack.isEmpty()) {
                bl = true;
                ++campfire.cookingTimes[i];
                if (campfire.cookingTimes[i] >= campfire.cookingTotalTimes[i]) {
                    SingleRecipeInput singleStackRecipeInput = new SingleRecipeInput(itemStack);
                    ItemStack itemStack2 = campfire.matchGetter.getRecipeFor(singleStackRecipeInput, world).map((recipe) -> {
                        return (recipe.value()).assemble(singleStackRecipeInput, world.registryAccess());
                    }).orElse(itemStack);
                    if (itemStack2.isItemEnabled(world.enabledFeatures())) {
                        Containers.dropItemStack(world, pos.getX(), pos.getY(), pos.getZ(), itemStack2);
                        campfire.itemsBeingCooked.set(i, ItemStack.EMPTY);
                        world.sendBlockUpdated(pos, state, state, 3);
                        world.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
                    }
                }
            }
        }

        if (bl) {
            setChanged(world, pos, state);
        }

    }

    public static void unlitServerTick(Level world, BlockPos pos, BlockState state, CherineCampfireBlockEntity campfire) {
        boolean bl = false;

        for (int i = 0; i < campfire.itemsBeingCooked.size(); ++i) {
            if (campfire.cookingTimes[i] > 0) {
                bl = true;
                campfire.cookingTimes[i] = Mth.clamp(campfire.cookingTimes[i] - 2, 0, campfire.cookingTotalTimes[i]);
            }
        }

        if (bl) {
            setChanged(world, pos, state);
        }

    }

    public static void clientTick(Level world, BlockPos pos, BlockState state, CherineCampfireBlockEntity campfire) {
        RandomSource random = world.random;
        int i;
        if (random.nextFloat() < 0.11F) {
            for (i = 0; i < random.nextInt(2) + 2; ++i) {
                CampfireBlock.makeParticles(world, pos, state.getValue(CampfireBlock.SIGNAL_FIRE), false);
            }
        }

        i = (state.getValue(CampfireBlock.FACING)).get2DDataValue();

        for (int j = 0; j < campfire.itemsBeingCooked.size(); ++j) {
            if (!(campfire.itemsBeingCooked.get(j)).isEmpty() && random.nextFloat() < 0.2F) {
                Direction direction = Direction.from2DDataValue(Math.floorMod(j + i, 4));
                double d = pos.getX() + 0.5 - direction.getStepX() * 0.3125F + direction.getClockWise().getStepX() * 0.3125F;
                double e = pos.getY() + 0.5;
                double g = pos.getZ() + 0.5 - direction.getStepZ() * 0.3125F + direction.getClockWise().getStepZ() * 0.3125F;

                for (int k = 0; k < 4; ++k) {
                    world.addParticle(ParticleTypes.SMOKE, d, e, g, 0.0, 5.0E-4, 0.0);
                }
            }
        }

    }

    public NonNullList<ItemStack> getItemsBeingCooked() {
        return itemsBeingCooked;
    }

    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        super.loadAdditional(nbt, registryLookup);
        itemsBeingCooked.clear();
        ContainerHelper.loadAllItems(nbt, itemsBeingCooked, registryLookup);
        int[] is;
        if (nbt.contains("CookingTimes", 11)) {
            is = nbt.getIntArray("CookingTimes");
            System.arraycopy(is, 0, cookingTimes, 0, Math.min(cookingTotalTimes.length, is.length));
        }

        if (nbt.contains("CookingTotalTimes", 11)) {
            is = nbt.getIntArray("CookingTotalTimes");
            System.arraycopy(is, 0, cookingTotalTimes, 0, Math.min(cookingTotalTimes.length, is.length));
        }

    }

    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        super.saveAdditional(nbt, registryLookup);
        ContainerHelper.saveAllItems(nbt, itemsBeingCooked, true, registryLookup);
        nbt.putIntArray("CookingTimes", cookingTimes);
        nbt.putIntArray("CookingTotalTimes", cookingTotalTimes);
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public CompoundTag getUpdateTag(HolderLookup.Provider registryLookup) {
        CompoundTag nbtCompound = new CompoundTag();
        ContainerHelper.saveAllItems(nbtCompound, itemsBeingCooked, true, registryLookup);
        return nbtCompound;
    }

    public Optional<RecipeHolder<CampfireCookingRecipe>> getRecipeFor(ItemStack stack) {
        return itemsBeingCooked.stream().noneMatch(ItemStack::isEmpty) ? Optional.empty() : matchGetter.getRecipeFor(new SingleRecipeInput(stack), level);
    }

    public boolean addItem(@Nullable LivingEntity user, ItemStack stack, int cookTime) {
        for (int i = 0; i < itemsBeingCooked.size(); ++i) {
            ItemStack itemStack = itemsBeingCooked.get(i);
            if (itemStack.isEmpty()) {
                cookingTotalTimes[i] = cookTime;
                cookingTimes[i] = 0;
                itemsBeingCooked.set(i, stack.consumeAndReturn(1, user));
                level.gameEvent(GameEvent.BLOCK_CHANGE, getBlockPos(), GameEvent.Context.of(user, getBlockState()));
                updateListeners();
                return true;
            }
        }

        return false;
    }

    private void updateListeners() {
        setChanged();
        getLevel().sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
    }

    public void clearContent() {
        itemsBeingCooked.clear();
    }

    protected void applyImplicitComponents(BlockEntity.DataComponentInput components) {
        super.applyImplicitComponents(components);
        (components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)).copyInto(getItemsBeingCooked());
    }

    protected void collectImplicitComponents(DataComponentMap.Builder componentMapBuilder) {
        super.collectImplicitComponents(componentMapBuilder);
        componentMapBuilder.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(getItemsBeingCooked()));
    }

    public void removeComponentsFromTag(CompoundTag nbt) {
        nbt.remove("Items");
    }
}
