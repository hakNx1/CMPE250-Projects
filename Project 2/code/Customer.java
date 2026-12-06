public class Customer {
    String tier;
    int total_spent;
    int loyalty_points;
    int current_employments;
    int total_employments;
    Dictionary<FreeLancer> blackList;
    String id;
    int blacklistCount;
    public Customer(String id){
        this.id = id;
        this.tier = "BRONZE";
        this.total_spent = 0;
        this.loyalty_points = 0;
        this.current_employments = 0;
        this.total_employments = 0;
        this.blackList = new Dictionary<FreeLancer>();
        this.blacklistCount = 0;
    }
    void addBlackList(FreeLancer f){ // adds a freelancer into blacklist
        this.blackList.put(f.id, f);
        this.blacklistCount++;
    }
    void unBlackList(FreeLancer f){ // deletes a freelancer from blacklist
        this.blackList.remove(f.id);
        this.blacklistCount--;
    }
    double getSubsidy(){ // returns the subsidy amount based on tier
        return switch (tier){
            case "BRONZE" -> 0.0;
            case "SILVER" -> 0.05;
            case "GOLD" -> 0.10;
            case "PLATINUM" -> 0.15;
            default -> -1;
        };
    }
    void completeJob(int price){ // updates when a job is finished
        double subsidy = this.getSubsidy();
        this.total_spent += (int)Math.floor(price * (1 - subsidy));
        this.loyalty_points += (int)Math.floor(price * (1 - subsidy));
        // this.updateTier();
    }
    void updateTier(){ // tier updates
        if(this.loyalty_points < 500) this.tier = "BRONZE";
        else if(this.loyalty_points < 2000) this.tier = "SILVER";
        else if(this.loyalty_points < 5000) this.tier = "GOLD";
        else this.tier = "PLATINUM";
    }
    void cancelJob(){ // loyalty is penalized if customer cancels
        this.loyalty_points -= 250;
        // this.updateTier();
    }
}
