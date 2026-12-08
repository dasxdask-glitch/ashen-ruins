package com.ashenruins;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class MoltenForgeMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final Player player;
    private final SimpleContainer inputs=new SimpleContainer(3) {
        @Override public void setChanged(){super.setChanged(); MoltenForgeMenu.this.slotsChanged(this);}
    };
    private final SimpleContainer output=new SimpleContainer(1);
    private boolean consuming;
    private static final Item[] INGREDIENTS={Items.NETHERITE_INGOT,Items.BLAZE_ROD,Items.GOLD_BLOCK};

    public MoltenForgeMenu(int id,Inventory inv) {this(id,inv,ContainerLevelAccess.NULL);}
    public MoltenForgeMenu(int id,Inventory inv,ContainerLevelAccess access) {
        super(AshenRuins.FORGE_MENU.get(),id);
        this.player=inv.player; this.access=access;
        for(int i=0;i<3;i++) {
            final int index=i;
            addSlot(new Slot(inputs,i,26+i*26,35){
                @Override public boolean mayPlace(ItemStack stack){return stack.is(INGREDIENTS[index]);}
            });
        }
        addSlot(new Slot(output,0,134,35){
            @Override public boolean mayPlace(ItemStack stack){return false;}
            @Override public boolean mayPickup(Player p){return p.level().isClientSide?hasItem():validIngredients()&&hasItem()&&stillValid(p);}
            @Override public void onTake(Player p,ItemStack stack){
                if(!p.level().isClientSide&&validIngredients()){
                    consuming=true;
                    for(int i=0;i<3;i++)inputs.removeItem(i,1);
                    consuming=false;
                    slotsChanged(inputs);
                    access.execute((level,pos)->level.playSound(null,pos,SoundEvents.ANVIL_USE,SoundSource.BLOCKS,.7F,1.15F));
                }
                super.onTake(p,stack);
            }
        });
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)addSlot(new Slot(inv,c+r*9+9,8+c*18,84+r*18));
        for(int c=0;c<9;c++)addSlot(new Slot(inv,c,8+c*18,142));
    }
    private boolean validIngredients(){
        for(int i=0;i<3;i++)if(!inputs.getItem(i).is(INGREDIENTS[i]))return false;
        return true;
    }
    @Override public void slotsChanged(Container container){
        if(!consuming&&!player.level().isClientSide) {
            output.setItem(0,validIngredients()?new ItemStack(AshenRuins.SCRAP.get()):ItemStack.EMPTY);
            broadcastChanges();
        }
    }
    @Override public boolean stillValid(Player p){return stillValid(access,p,AshenRuins.SOULFORGE.get());}
    @Override public boolean canTakeItemForPickAll(ItemStack stack,Slot slot){return slot.container!=output&&super.canTakeItemForPickAll(stack,slot);}
    @Override public void removed(Player p){
        super.removed(p);
        if(!p.level().isClientSide){consuming=true;clearContainer(p,inputs);output.clearContent();consuming=false;}
    }
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        Slot slot=slots.get(index);
        if(!slot.hasItem()||!slot.mayPickup(p))return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),original=stack.copy();
        if(index==3){
            if(!moveItemStackTo(stack,4,40,true))return ItemStack.EMPTY;
        }else if(index<3){
            if(!moveItemStackTo(stack,4,40,false))return ItemStack.EMPTY;
        }else{
            int target=-1;
            for(int i=0;i<3;i++)if(stack.is(INGREDIENTS[i])){target=i;break;}
            if(target<0||!moveItemStackTo(stack,target,target+1,false)){
                if(index<31){if(!moveItemStackTo(stack,31,40,false))return ItemStack.EMPTY;}
                else if(!moveItemStackTo(stack,4,31,false))return ItemStack.EMPTY;
            }
        }
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        if(stack.getCount()==original.getCount())return ItemStack.EMPTY;
        slot.onTake(p,original);
        return original;
    }
}
