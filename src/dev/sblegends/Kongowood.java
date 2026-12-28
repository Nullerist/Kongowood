package dev.sblegends;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.slasharts.SlashArts;
import mods.flammpfeil.slashblade.init.DefaultResources;
import mods.flammpfeil.slashblade.util.AttackManager;
import mods.flammpfeil.slashblade.util.KnockBacks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.WeakHashMap;

@Mod("sblegends")
public final class Kongowood {
 private static final String ID="sblegends", ART="thousand_forgings";
 private static final ResourceLocation CUT=ResourceLocation.fromNamespaceAndPath(ID,ART);
 private static final ResourceLocation END=ResourceLocation.fromNamespaceAndPath("slashblade","drive_vertical_end");
 public Kongowood(){
  IEventBus bus=FMLJavaModLoadingContext.get().getModEventBus();
  DeferredRegister<ComboState> moves=DeferredRegister.create(ComboState.REGISTRY_KEY,ID);
  DeferredRegister<SlashArts> arts=DeferredRegister.create(SlashArts.REGISTRY_KEY,ID);
  DeferredRegister<RecipeSerializer<?>> serializers=DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS,ID);
  moves.register(ART,Kongowood::buildMove);
  arts.register(ART,()->new SlashArts(e->CUT).setComboStateJust(e->CUT).setComboStateSuper(e->CUT).setProudSoulCost(80));
  serializers.register(KongowoodRecipe.SERIALIZER_PATH,()->KongowoodRecipe.SERIALIZER);
  moves.register(bus);
  arts.register(bus);
  serializers.register(bus);
  MinecraftForge.EVENT_BUS.addListener(Kongowood::tick);
 }
 private static final WeakHashMap<Player,Long> until=new WeakHashMap<>();
 private static boolean holding(Player p){
  if(!p.m_6084_() || p.m_5833_())return false;
  ISlashBladeState s=((ICapabilityProvider)(Object)p.m_21205_()).getCapability(ItemSlashBlade.BLADESTATE).orElse(null);
  return s!=null&&!s.isBroken()&&"item.sblegends.kongowood".equals(s.getTranslationKey());
 }
 private static void tick(TickEvent.PlayerTickEvent event){
  Player p=event.player;
  if(event.phase!=TickEvent.Phase.END||p.m_9236_().m_5776_())return;
  if(!holding(p)){until.remove(p);return;}
  long now=p.m_9236_().m_46467_();
  Long end=until.get(p);
  int left=end==null?0:(int)(end-now);
  if(end!=null&&left<=0)until.remove(p);
  protect(p,left);
 }
 private static void protect(Player p,int left){
  MobEffectInstance old=p.m_21124_(MobEffects.f_19606_);
  int amp=left>0?4:3;
  int ticks=left>0?Math.min(6,left):6;
  if(old!=null&&(old.m_19564_()>amp||(old.m_19564_()==amp&&
     (old.m_19557_()<0||old.m_19557_()>1||old.m_19557_()>=ticks))))return;
  p.m_7292_(new MobEffectInstance(MobEffects.f_19606_,ticks,amp,true,false,true));
 }
 private static ComboState buildMove(){
  return ComboState.Builder.newInstance().startAndEnd(1600,1659).priority(50)
    .motionLoc(DefaultResources.ExMotionLocation).speed(1.35f)
    .next(e->ComboStateRegistry.NONE.getId()).nextOfTimeout(e->END)
    .addTickAction(ComboState.TimeLineTickAction.getBuilder()
      .put(2,e->{
       if(!e.m_9236_().m_5776_()&&e instanceof Player && holding((Player)e)){
        Player p=(Player)e;
        until.put(p,p.m_9236_().m_46467_()+50L);
        protect(p,50);
       }
       strike(e,40,0xc67839,0.55,false);
      })
      .put(5,e->strike(e,-40,0xf1ad46,0.65,false))
      .put(8,e->strike(e,0,0xffce63,0.80,false))
      .put(12,e->strike(e,90,0xffedaa,1.65,true)).build()).build();
 }
 private static void strike(LivingEntity e,float angle,int color,double power,boolean end){
  if(e.m_9236_().m_5776_())return;
  AttackManager.doSlash(e,angle,color,new Vec3(0,0,0),false,end,power,end?KnockBacks.smash:KnockBacks.cancel);
 }
}
