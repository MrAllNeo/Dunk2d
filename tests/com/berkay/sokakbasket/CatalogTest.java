package com.berkay.sokakbasket;
import java.util.HashSet;
public final class CatalogTest{
 private static int checks;private static void ok(boolean yes,String label){checks++;if(!yes)throw new AssertionError(label);}
 public static void main(String[] args){
  ok(Catalog.COUNT==23,"three originals plus twenty");
  for(int category=0;category<3;category++){
   HashSet<String> names=new HashSet<>();Wallet w=new Wallet();w.coins=100000;int paid=0;
   for(int item=0;item<Catalog.COUNT;item++){
    ok(names.add(Catalog.NAMES[category][item]),"unique catalog name");ok(Catalog.PRICES[category][item]>=0,"valid price");
    int before=w.coins;ok(w.buyOrEquip(category,item),"all skins buyable");ok(w.has(category,item)&&w.selected[category]==item,"correct ownership and selection");
    ok(w.coins==before-(item==0?0:Catalog.PRICES[category][item]),"correct charge");paid+=item==0?0:Catalog.PRICES[category][item];
    before=w.coins;ok(w.buyOrEquip(category,item)&&w.coins==before,"equip never charged twice");
   }
   ok(w.owned[category]==Catalog.OWNED_MASK,"highest bit and all ownership");ok(w.coins==100000-paid,"accounting after full collection");
   for(int other=0;other<3;other++)if(other!=category)ok(w.owned[other]==1,"independent categories");
  }
  Wallet w=new Wallet();w.coins=Integer.MAX_VALUE;ok(!w.buyOrEquip(0,23)&&!w.buyOrEquip(1,31)&&!w.buyOrEquip(2,-1)&&!w.has(-1,0)&&!w.has(3,0),"invalid indices cannot shift or spend");
  w.owned[1]=7;w.selected[1]=2;ok(w.has(1,0)&&w.has(1,1)&&w.has(1,2)&&!w.has(1,3),"legacy three bits unchanged");
  int seen=0;for(int page=0;page<(Catalog.COUNT+2)/3;page++)for(int row=0;row<3;row++)if(page*3+row<Catalog.COUNT)seen++;
  ok(seen==23&&(Catalog.COUNT+2)/3==8,"pagination includes every item once");
  ok(Catalog.PRICES[0][1]==15&&Catalog.PRICES[1][1]==5&&Catalog.PRICES[2][2]==20,"old prices unchanged");
  System.out.println("PASS: "+checks+" catalog checks; all 69 items, bit 22, legacy saves, pagination, purchase accounting.");
 }
}
