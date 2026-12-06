import java.util.ArrayList;
public class Heap {
    Dictionary<Integer> positionMap;
    ArrayList<FreeLancer> heap;

    public Heap() {
        this.heap = new ArrayList<>();
        this.positionMap = new Dictionary<>();
    }

    public boolean compare(FreeLancer a, FreeLancer b){
        // compares the composite scores and id's of freelancers a and b
        if(b == null) return true;

        int scoreA = a.compositeScore();
        int scoreB = b.compositeScore();

        if(scoreA > scoreB) return true;
        if(scoreA < scoreB) return false;
        return a.id.compareTo(b.id) < 0;
    }

    void insert(FreeLancer f){
        // put into last location, then percolate up
        heap.add(f);
        int idx = heap.size() - 1;
        positionMap.put(f.id, idx);
        percUp(idx);
    }

    void percUp(int idx){
        FreeLancer moving = heap.get(idx); // cache the moving element
        int movingScore = moving.compositeScore(); // cache score

        int cur = idx;
        while(cur > 0){
            int parentIdx = (cur - 1) >> 1;
            FreeLancer parentNode = heap.get(parentIdx);
            int parentScore = parentNode.compositeScore();

            // check if we should continue
            if(movingScore > parentScore ||
                    (movingScore == parentScore && moving.id.compareTo(parentNode.id) < 0)){

                // move parent down (we don't swap yet)
                heap.set(cur, parentNode);
                positionMap.put(parentNode.id, cur);
                cur = parentIdx;
            } else {
                break;
            }
        }

        // place the moving element in its final position
        heap.set(cur, moving);
        positionMap.put(moving.id, cur);
    }

    FreeLancer top(){
        if(heap.isEmpty()) return null;
        return heap.get(0);
    }

    FreeLancer pop(){
        if(heap.isEmpty()) return null;
        // remove the first element
        FreeLancer f = heap.get(0);
        positionMap.remove(f.id);
        // put the last element into the hole
        int lastIdx = heap.size() - 1;
        FreeLancer last = heap.get(lastIdx);
        heap.remove(lastIdx);

        if(heap.isEmpty()) return f;

        heap.set(0, last);
        positionMap.put(last.id, 0);
        // percolate down from the top
        percDown(0);
        return f;
    }

    void percDown(int idx){

        FreeLancer moving = heap.get(idx);
        int movingScore = moving.compositeScore();
        int heapSize = heap.size();

        int cur = idx;
        int leftIdx = (cur << 1) + 1; // left child

        while(leftIdx < heapSize){
            // find the greater child and swap with it if we are smaller
            int greaterChildIdx = leftIdx;
            FreeLancer greaterChild = heap.get(leftIdx);
            int greaterScore = greaterChild.compositeScore();

            int rightIdx = leftIdx + 1;
            if(rightIdx < heapSize){
                FreeLancer rightChild = heap.get(rightIdx);
                int rightScore = rightChild.compositeScore();

                // find greater child
                if(rightScore > greaterScore ||
                        (rightScore == greaterScore && rightChild.id.compareTo(greaterChild.id) < 0)){
                    greaterChildIdx = rightIdx;
                    greaterChild = rightChild;
                    greaterScore = rightScore;
                }
            }

            // check if we should continue
            if(greaterScore > movingScore ||
                    (greaterScore == movingScore && greaterChild.id.compareTo(moving.id) < 0)){

                // move child up
                heap.set(cur, greaterChild);
                positionMap.put(greaterChild.id, cur);
                cur = greaterChildIdx;
                leftIdx = (cur << 1) + 1;
            } else { // if we are bigger we stop
                break;
            }
        }

        // place the moving element in its final position
        heap.set(cur, moving);
        positionMap.put(moving.id, cur);
    }

    boolean delete(FreeLancer f){
        if(!positionMap.containsKey(f.id)) return false;

        int index = positionMap.get(f.id);
        positionMap.remove(f.id);

        int lastIdx = heap.size() - 1;
        // if last element deletion is easy
        if(index == lastIdx){
            heap.remove(lastIdx);
            return true;
        }
        // otherwise we put the last element in the hole created
        FreeLancer last = heap.get(lastIdx);
        heap.remove(lastIdx);
        heap.set(index, last);
        positionMap.put(last.id, index);

        // try percolating up
        if(index > 0){
            int parentIdx = (index - 1) >> 1;
            if(compare(heap.get(index), heap.get(parentIdx))){
                percUp(index);
                return true;
            }
        }
        // otherwise percolate down
        percDown(index);
        return true;
    }

    boolean isEmpty() {
        return heap.isEmpty();
    }
}
