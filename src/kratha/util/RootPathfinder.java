package kratha.util;

import arc.math.*;
import arc.math.geom.*;
import arc.struct.*;
import mindustry.world.*;
import mindustry.gen.*;
import kratha.world.blocks.terraplasm.*;
import java.util.*;

import static mindustry.Vars.*;

//Greedy best first search for items in roots
//@return order sequence is to -> from
public class RootPathfinder{
  public Seq findPath(Building from, Building to){
    return findPath(from.tile.x,from.tile.y,to.tile.x,to.tile.y);
  }
  public Seq findPath(int fromx, int fromy, int tox, int toy){
    int limit=0;
    int maxLimit=1000;
    boolean notFound=false;
    Tile targetTile=world.tile(tox,toy);
    if(targetTile==null||targetTile.build==null){
      return new Seq();
    }
    Building target=targetTile.build;
    ObjectMinHeap queue=new ObjectMinHeap();
    Map<Integer,Node> visited=new HashMap<>();
    visited.put(Point2.pack(fromx,fromy),new Node(fromx,fromy,fromx,fromy,Mathf.dst(fromx,fromy,tox,toy)));
    Node lastTrace=null;
    while(true){
      for(Node n : visited.values()){
        if(!n.checked){
          Tile doneTile=world.tile(n.x,n.y);
          if(doneTile==null||doneTile.build==null){
            continue;
          }
          int bsize=doneTile.build.block.size;
          for(int j=0;j<4;j++){
            int gx=Geometry.d4[j].x;
            int gy=Geometry.d4[j].y;
            if(gx>0||gx%2!=0){
              gx*=bsize;
            }else{
              gx*=bsize-1;
            }
            if(gy>0||gy%2!=0){
              gy*=bsize;
            }else{
              gy*=bsize-1;
            }
            int ax=n.x+gx;
            int ay=n.y+gy;
            Tile a=world.tile(ax,ay);
            if(a!=null&&a.build!=null&&a.build.block instanceof Root){
              if(!visited.containsKey(Point2.pack(ax,ay))){
                float penality=a.build.items.total()>0?4:0;
                float value=Mathf.dst(ax,ay,tox,toy)+penality;
                queue.add(new Node(ax,ay,n.x,n.y,value),value);
              }
            }else if(a!=null&&a.build!=null&&a.build==target){
              queue.add(new Node(ax,ay,n.x,n.y,0),0);
            }
          }
          n.checked=true;
        }
      }
      if(queue.size<=0||limit>maxLimit){
        notFound=true;
        break;
      }
      Node priority=(Node)queue.pop();
      visited.put(Point2.pack(priority.x,priority.y),priority);
      if(priority.value==0){
        lastTrace=priority;
        break;
      }
      limit++;
    }
    if(notFound||lastTrace==null){
      return new Seq();
    }
    Seq trace=new Seq();
    limit=0;
    trace.add(new Point2(lastTrace.x,lastTrace.y));
    while(limit<maxLimit){
      Node n=visited.get(Point2.pack(lastTrace.px,lastTrace.py));
      if(n.isSource()){
        break;
      }
      trace.add(new Point2(n.x,n.y));
      lastTrace=n;
      limit++;
    }
    return trace;
  }
  protected boolean hasPos(Seq seq,int x,int y){
    for(int i=0;i<seq.size;i++){
      if(seq.get(i) instanceof Node n){
        if(n.x==x&&n.y==y){
          return true;
        }
      }
    }
    return false;
  }
  protected boolean hasPos2(Seq seq,int x,int y){
    for(int i=0;i<seq.size;i++){
      if(seq.get(i) instanceof Point2 n){
        if(n.x==x&&n.y==y){
          return true;
        }
      }
    }
    return false;
  }
  protected int findPos(Seq seq,int x,int y){
    for(int i=0;i<seq.size;i++){
      if(seq.get(i) instanceof Node n){
        if(n.x==x&&n.y==y){
          return i;
        }
      }
    }
    return -1;
  }

  protected class Node{
    public int x;
    public int y;
    public int px;
    public int py;
    public float value;
    public boolean checked=false;
    public Node(int x,int y,int px,int py,float value){
      this.x=x;
      this.y=y;
      this.px=px;
      this.py=py;
      this.value=value;
    }
    public boolean isSource(){
      return x==px&&y==py;
    }
  }
}