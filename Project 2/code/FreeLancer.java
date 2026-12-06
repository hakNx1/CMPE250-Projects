import java.math.*;
public class FreeLancer {
    int[] skill;
    int cancellations;
    int completions;
    double avg_rating;
    boolean burnout;
    String id;
    int price;
    String service;
    boolean available;
    int current_work; // resets when a month passes
    int current_cancellations; // also resets with new month
    Customer boss;
    int new_price; String new_service;
    public FreeLancer(String id, String service, int price, int[] skill){
        this.id = id;
        this.service = service;
        this.price = price;
        this.skill = skill;
        this.cancellations = 0;
        this.completions = 0;
        this.avg_rating = 5.0;
        this.burnout = false;
        this.available = true;
        this.current_work = 0;
        this.boss = null;
        this.current_cancellations = 0;
        this.new_price = 0;
        this.new_service = null;
    }
    public int compositeScore(){ // computes the composite score
        int[] S = Main.convert(service); // get the service scores
        assert S != null;
        double reliability = (cancellations + completions > 0) ? (double)completions / (double)(cancellations + completions) : 1.0;
        double ratingScore = avg_rating / 5.0;
        double burnOut = burnout ? 0.45 : 0.0;
        double skillScore = 0.0; double sum = 0;
        for(int i = 0; i < 5; i++){
            skillScore += (skill[i] * S[i]); // compute dot product
            sum += S[i]; // compute the denominator
        }
        sum *= 100.0; skillScore /= sum;
        double total = 0.55 * skillScore + 0.25 * ratingScore + 0.20 * reliability - burnOut;
        return (int)Math.floor(10000 * total);
    }
    void finishJob(int rating){ // updates when freelancer finishes the job
        this.available = true;
        this.boss = null;
        this.completions++;
        this.current_work++;
        int n = this.completions + this.cancellations;
        this.avg_rating = (this.avg_rating * n + rating) / (double)(n + 1);
        if(rating >= 4){
            int[] updatedSkills = Main.primarySkills(this.service);
            assert updatedSkills != null;
            this.skill[updatedSkills[0]] += 2; this.skill[updatedSkills[0]] = Math.min(100, this.skill[updatedSkills[0]]);
            this.skill[updatedSkills[1]] += 1; this.skill[updatedSkills[1]] = Math.min(100, this.skill[updatedSkills[1]]);
            this.skill[updatedSkills[2]] += 1; this.skill[updatedSkills[2]] = Math.min(100, this.skill[updatedSkills[2]]);
        }
    }
    boolean cancelJob(){ // updates when freelancer cancels the job
        this.available = true;
        this.boss = null;
        this.cancellations++;
        this.current_cancellations++;
        int n = this.completions + this.cancellations;
        this.avg_rating = (this.avg_rating * n) / (double)(n + 1);
        for(int i = 0; i < 5; i++){
            this.skill[i] -= 3;
            this.skill[i] = Math.max(0, this.skill[i]);
        }
        return this.current_cancellations >= 5;
    }
    void holdChanges(int new_price, String new_service){ // hold record of the changes
        this.new_price = new_price;
        this.new_service = new_service;
    }
    void applyChanges(){ // for applying changes at the end of the month
        this.price = (this.new_price != 0) ? this.new_price : this.price;
        this.service = (this.new_service != null) ? this.new_service : this.service;
        this.new_price = 0; // reset the parameters
        this.new_service = null;
        if(this.current_work >= 5) this.burnout = true;
        if(this.current_work <= 2) this.burnout = false;
        this.current_work = 0;
        this.current_cancellations = 0;
    }
    boolean doesChange(){ // checks whether an "expensive" change happened
        if(this.new_service != null && !this.new_service.equals(this.service)) return true;
        if(this.current_work >= 5 && !this.burnout) return true;
        if(this.current_work <= 2 && this.burnout) return true;
        return false;
    }
    void lightChanges(){ // we don't need to change its heap
        this.price = (this.new_price != 0) ? this.new_price : this.price;
        this.new_price = 0; // reset the parameters
        this.new_service = null;
        this.current_work = 0;
        this.current_cancellations = 0;
    }
    void updateSkill(int[] new_skills){ // update skills
        for(int i = 0; i < 5; i++){
            this.skill[i] = new_skills[i];
        }
    }
}
