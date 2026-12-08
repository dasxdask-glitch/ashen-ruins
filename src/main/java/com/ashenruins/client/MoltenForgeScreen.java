package com.ashenruins.client;
import com.ashenruins.MoltenForgeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;

public final class MoltenForgeScreen extends AbstractContainerScreen<MoltenForgeMenu> {
    public MoltenForgeScreen(MoltenForgeMenu menu,Inventory inv,Component title){
        super(menu,inv,title); imageWidth=176;imageHeight=166;inventoryLabelY=73;
    }
    private void well(GuiGraphics g,int x,int y,int size){
        g.fill(x-1,y-1,x+size+1,y+size+1,0xffa69338);
        g.fill(x,y,x+size,y+size,0xff241014);
        g.fill(x,y,x+size,y+1,0xff100608);
        g.fill(x,y,x+1,y+size,0xff100608);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
        int x=leftPos,y=topPos;
        g.fill(x,y,x+176,y+166,0xff29080c);
        g.fill(x+2,y+2,x+174,y+164,0xff947c28);
        g.fill(x+4,y+4,x+172,y+162,0xff452027);
        g.fill(x+8,y+18,x+168,y+67,0xff210a10);
        for(int i=0;i<3;i++)well(g,x+26+i*26,y+35,16);
        well(g,x+134,y+35,16);
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)well(g,x+8+c*18,y+84+r*18,16);
        for(int c=0;c<9;c++)well(g,x+8+c*18,y+142,16);
        g.fill(x+100,y+42,x+123,y+45,0xffe6b83d);
        g.fill(x+119,y+38,x+123,y+49,0xffe6b83d);
        g.fill(x+123,y+41,x+127,y+46,0xffe6b83d);
        g.drawString(font,Component.literal("+"),x+44,y+39,0xffe6b83d,false);
        g.drawString(font,Component.literal("+"),x+70,y+39,0xffe6b83d,false);
        var icons=new net.minecraft.world.item.Item[]{Items.NETHERITE_INGOT,Items.BLAZE_ROD,Items.GOLD_BLOCK};
        for(int i=0;i<3;i++)if(!menu.getSlot(i).hasItem()){
            g.renderItem(new net.minecraft.world.item.ItemStack(icons[i]),x+26+i*26,y+35);
            g.fill(x+26+i*26,y+35,x+42+i*26,y+51,0x990e0708);
        }
    }
    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY){
        g.drawString(font,title,8,7,0xffffd66b,false);
        g.drawString(font,Component.translatable("screen.ashenruins.forge.ingredients"),10,21,0xffe1c29b,false);
        g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xffffd66b,false);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        super.render(g,mouseX,mouseY,partial);renderTooltip(g,mouseX,mouseY);
    }
}
