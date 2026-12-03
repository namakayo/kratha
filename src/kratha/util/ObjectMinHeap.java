package kratha.util;

public class ObjectMinHeap{
  public int size;
  private Node[] nodes;
  
  public ObjectMinHeap(){
    this(16);
  }
  
  public ObjectMinHeap(int capacity){
    nodes=new Node[capacity];
  }
  
  public void add(Object object, float value){
    if(size==nodes.length){
      Node[] newNodes=new Node[size<<1];
      System.arraycopy(nodes,0,newNodes,0,size);
      nodes=newNodes;
    }
    Node node=new Node();
    node.index=size;
    node.value=value;
    node.object=object;
    nodes[size]=node;
    up(size++);
  }
  
  public Object pop(){
    return remove(0);
  }
  
  public Object remove(int index){
    Node[] nodes=this.nodes;
    Node removed=nodes[index];
    nodes[index]=nodes[--size];
    nodes[size]=null;
    if(size>0&&index<size){
      if(index>0&&nodes[index].value<nodes[parentIndex(index)].value){
        up(index);
      }else{
        down(index);
      }
    }
    if(size>0&&index<size)down(index);
    return removed.object;
  }
  
  private void up(int index){
    Node[] nodes=this.nodes;
    Node node=nodes[index];
    float value=node.value;
    while(index>0){
      int parentIndex=parentIndex(index);
      Node parent=nodes[parentIndex];
      if(value<parent.value){
        nodes[index]=parent;
        parent.index=index;
        index=parentIndex;
      }else{
        break;
      }
    }
    nodes[index]=node;
    node.index=index;
  }
  private void down(int index){
    Node[] nodes=this.nodes;
    int size=this.size;
    Node node=nodes[index];
    float value=node.value;
    while(true){
      int leftIndex=leftIndex(index);
      if(leftIndex>=size)break;
      int rightIndex=leftIndex+1;
      
      //always have leftnode
      Node leftNode=nodes[leftIndex];
      float leftValue=leftNode.value;
      
      if(rightIndex<size){
        //if have rightnode
        Node rightNode=nodes[rightIndex];
        float rightValue=rightNode.value;
        if(leftValue<rightValue){
          //use left
          if(leftValue<value){
            nodes[index]=leftNode;
            leftNode.index=leftIndex;
            index=leftIndex;
          }else{
            break;
          }
        }else{
          //use right
          if(rightValue<value){
            nodes[index]=rightNode;
            rightNode.index=rightIndex;
            index=rightIndex;
          }else{
            break;
          }
        }
      }else{
        //if no rightnode
        //use left
        if(leftValue<value){
          nodes[index]=leftNode;
          leftNode.index=leftIndex;
          index=leftIndex;
        }else{
          break;
        }
      }
    }
    nodes[index]=node;
    node.index=index;
  }
  
  private int parentIndex(int index){
    return (index-1)>>1;
  }
  private int leftIndex(int index){
    return 1+(index<<1);
  }
  private int rightIndex(int index){
    return leftIndex(index)+1;
  }
  
  //only outputs array of the value (as raw array)
  public String toStringDebug(){
    StringBuilder buffer=new StringBuilder();
    for (Node node : nodes){
      if (buffer.length()>0){
        buffer.append(", ");
      }
      if(node!=null)buffer.append(node.value);
    }
    return buffer.toString();
  }
  
  protected class Node{
    public int index;
    public float value;
    public Object object;
  }
}