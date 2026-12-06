import java.io.*;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Main entry point for GigMatch Pro platform.
 */
public class Main{

    static int[][] serviceScores = {
            {70, 60, 50, 85, 90},  // paint
            {95, 75, 85, 80, 90},  // web_dev
            {75, 85, 95, 70, 85},  // graphic_design
            {50, 50, 30, 95, 95},  // data_entry
            {80, 95, 70, 90, 75},  // tutoring
            {40, 60, 40, 90, 85},  // cleaning
            {70, 85, 90, 80, 95},  // writing
            {85, 80, 90, 75, 90},  // photography
            {85, 65, 60, 90, 85},  // plumbing
            {90, 65, 70, 95, 95}   // electrical
    };
    Dictionary<Customer> allCustomers = new Dictionary<Customer>();
    Dictionary<FreeLancer> allFreelancers = new Dictionary<FreeLancer>();
    ArrayList<Heap> heaps = new ArrayList<>();
    ArrayList<FreeLancer> changers = new ArrayList<>(); // the ones that will change their services



    public static void main(String[] args) {
        long startTime = System.nanoTime();
        Locale.setDefault(Locale.US);
        if (args.length != 2) {
            System.err.println("Usage: java Main <input_file> <output_file>");
            System.exit(1);
        }

        String inputFile = args[0];
        String outputFile = args[1];

        Main platform = new Main();
        platform.runProcess(inputFile, outputFile);
//        long endTime = System.nanoTime();
//        double elapsedTime = endTime - startTime;
//        double durationSeconds = elapsedTime / 1_000_000_000.0;
//        System.out.println("Elapsed time: " + durationSeconds + " seconds");
    }
    public void runProcess(String inputFile, String outputFile){
        for(int i = 0; i < 10; i++){
            heaps.add(new Heap()); // 10 different heaps
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                // processCommand(line, writer);
                String[] parts = line.split(" ");
                String operation = parts[0];
                try {
                    String result = "";

                    switch (operation) {
                        case "register_customer":
                            // Format: register_customer customerID
                            register_customer(parts, operation, writer);
                            break;

                        case "register_freelancer":
                            // Format: register_freelancer freelancerID serviceName basePrice T C R E A
                            register_freelancer(parts, operation, writer);
                            break;

                        case "request_job":
                            // Format: request_job customerID serviceName topK
                            request_job(parts, operation, writer);
                            break;

                        case "employ_freelancer":
                            // Format: employ_freelancer customerID freelancerID
                            employ_freelancer(parts, operation, writer);
                            break;

                        case "complete_and_rate":
                            // Format: complete_and_rate freelancerID rating
                            complete_and_rate(parts, operation, writer);
                            break;

                        case "cancel_by_freelancer":
                            // Format: cancel_by_freelancer freelancerID
                            cancel_by_freelancer(parts, operation, writer);
                            break;

                        case "cancel_by_customer":
                            // Format: cancel_by_customer customerID freelancerID
                            cancel_by_customer(parts, operation, writer);
                            break;

                        case "blacklist":
                            // Format: blacklist customerID freelancerID
                            blacklist(parts, operation, writer);
                            break;

                        case "unblacklist":
                            // Format: unblacklist customerID freelancerID
                            unblacklist(parts, operation, writer);
                            break;

                        case "change_service":
                            // Format: change_service freelancerID newService newPrice
                            change_service(parts, operation, writer);
                            break;

                        case "simulate_month":
                            // Format: simulate_month
                            simulate_month(parts, operation, writer);
                            break;

                        case "query_freelancer":
                            // Format: query_freelancer freelancerID
                            query_freelancer(parts, operation, writer);
                            break;

                        case "query_customer":
                            // Format: query_customer customerID
                            query_customer(parts, operation, writer);
                            break;

                        case "update_skill":
                            // Format: update_skill freelancerID T C R E A
                            update_skill(parts, operation, writer);
                            break;

                        default:
                            result = "Unknown command: " + operation;
                    }
                    writer.newLine();
                } catch (Exception e) {
                    writer.write("Error processing command: " + line);
                    writer.newLine();
                }

            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    // ALL HELPER FUNCTIONS
    public static int[] convert(String service){
        // convert service to its scores
        int index = idx(service);
        if(index == -1) return null;
        return serviceScores[index];
    }
    public static int idx(String service){
        // returns the index of the service
        return switch (service){
            case "paint" -> 0;
            case "web_dev" -> 1;
            case "graphic_design" -> 2;
            case "data_entry" -> 3;
            case "tutoring" -> 4;
            case "cleaning" -> 5;
            case "writing" -> 6;
            case "photography" -> 7;
            case "plumbing" -> 8;
            case "electrical" -> 9;
            default -> -1;
        };
    }
    public static String rev(int index){
        // function for reverse mapping index -> service
        return switch (index) {
            case 0 -> "paint";
            case 1 -> "web_dev";
            case 2 -> "graphic_design";
            case 3 -> "data_entry";
            case 4 -> "tutoring";
            case 5 -> "cleaning";
            case 6 -> "writing";
            case 7 -> "photography";
            case 8 -> "plumbing";
            case 9 -> "electrical";
            default -> null;
        };
    }
    public static int[] primarySkills(String service){
        // returns the indices of largest, second largest, third largest for a service
        int index = idx(service);
        return switch (index) {
            case 0 -> new int[]{4, 3, 0};
            case 1 -> new int[]{0, 4, 2};
            case 2 -> new int[]{2, 1, 4};
            case 3 -> new int[]{3, 4, 0};
            case 4 -> new int[]{1, 3, 0};
            case 5 -> new int[]{3, 4, 1};
            case 6 -> new int[]{4, 2, 1};
            case 7 -> new int[]{2, 4, 0};
            case 8 -> new int[]{3, 0, 4};
            case 9 -> new int[]{3, 4, 0};
            default -> null;
        };
    }
    public void register_customer(String[] parts, String operation, BufferedWriter writer) throws IOException {
        // registers a customer by adding into dictionary
        String id = parts[1];
        if(allCustomers.containsKey(id)){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        allCustomers.put(id, new Customer(id));
        writer.write("registered customer " + id);
    }
    public void register_freelancer(String[] parts, String operation, BufferedWriter writer) throws IOException{
        String id = parts[1]; String service = parts[2];
        int serviceIndex = idx(service);
        if(allFreelancers.containsKey(id) || serviceIndex == -1){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        int price = Integer.parseInt(parts[3]);
        int[] skills = new int[5];
        boolean check = true;
        for(int i = 0; i < 5; i++){
            skills[i] = Integer.parseInt(parts[i + 4]);
            if(skills[i] < 0 || skills[i] > 100) check = false;
        }
        // if price <= 0 or skills are not appropriate
        if(price <= 0 || !check){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        // add the freelancer into dictionary
        FreeLancer f = new FreeLancer(id, service, price, skills);
        allFreelancers.put(id, f);
        heaps.get(serviceIndex).insert(f); // insert the freelancer in the correct heap
        writer.write("registered freelancer " + id);
    }
    public void request_job(String[] parts, String operation, BufferedWriter writer) throws IOException{
        String id = parts[1]; String service = parts[2];
        int serviceIndex = idx(service);
        if(!allCustomers.containsKey(id) || serviceIndex == -1){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        Customer customer = allCustomers.get(id);
        int k = Integer.parseInt(parts[3]); int selected = 0;
        ArrayList<FreeLancer> deleted = new ArrayList<>(); // will be added back
        ArrayList<FreeLancer> available = new ArrayList<>(); // will be added back (except the one employed)
        while(selected < k){ // try to select the best as long as it is blacklisted
            if(heaps.get(serviceIndex).isEmpty()) break;
            FreeLancer f = heaps.get(serviceIndex).pop();
            if(customer.blackList.containsKey(f.id)){
                deleted.add(f);
            }
            else{
                selected++;
                available.add(f);
            }
        }
        if(selected == 0){ // no freelancers found
            writer.write("no freelancers available.");
            for(FreeLancer f : deleted){
                heaps.get(serviceIndex).insert(f);
            }
            return;
        }
        writer.write("available freelancers for " + service + " (top " + selected + "):\n");
        for(FreeLancer f : available){
            writer.write(f.id + " - composite: " + f.compositeScore() + ", price: " + f.price + ", rating: " + String.format("%.1f", f.avg_rating));
            writer.newLine();
        }
        writer.write("auto-employed best freelancer: " + available.getFirst().id + " for customer " + customer.id);
        // update customer and freelancer
        allCustomers.get(id).current_employments++;
        allCustomers.get(id).total_employments++;
        available.getFirst().available = false;
        available.getFirst().boss = allCustomers.get(id);
        for(FreeLancer f : deleted){
            heaps.get(serviceIndex).insert(f); // add back
        }
        for(int i = 1; i < available.size(); i++){
            heaps.get(serviceIndex).insert(available.get(i)); // add back (except the one employed)
        }
    }
    public void employ_freelancer(String[] parts, String operation, BufferedWriter writer) throws IOException{
        String cust_id = parts[1]; String freelancer_id = parts[2];
        // check base conditions
        if(!allCustomers.containsKey(cust_id) || !allFreelancers.containsKey(freelancer_id)){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        if(allCustomers.get(cust_id).blackList.containsKey(freelancer_id)){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        if(!allFreelancers.get(freelancer_id).available){
            writer.write("no freelancers available");
            return;
        }
        String service = allFreelancers.get(freelancer_id).service;
        writer.write(cust_id + " employed " + freelancer_id + " for " + service);
        // update customer and freelancer
        allCustomers.get(cust_id).current_employments++;
        allCustomers.get(cust_id).total_employments++;
        allFreelancers.get(freelancer_id).available = false;
        allFreelancers.get(freelancer_id).boss = allCustomers.get(cust_id);
        int serviceIndex = idx(service);
        heaps.get(serviceIndex).delete(allFreelancers.get(freelancer_id)); // delete from the heap
    }
    public void complete_and_rate(String[] parts, String operation, BufferedWriter writer) throws IOException{
        String freelancer_id = parts[1]; int rating = Integer.parseInt(parts[2]);
        if(!allFreelancers.containsKey(freelancer_id)){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        if(allFreelancers.get(freelancer_id).available){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        String cust_id = allFreelancers.get(freelancer_id).boss.id;
        int serviceIndex = idx(allFreelancers.get(freelancer_id).service);
        // update freelancer
        allFreelancers.get(freelancer_id).finishJob(rating);
        // add it back to the heap
        heaps.get(serviceIndex).insert(allFreelancers.get(freelancer_id));
        // update its boss
        allCustomers.get(cust_id).completeJob(allFreelancers.get(freelancer_id).price);
        writer.write(freelancer_id + " completed job for " + cust_id + " with rating " + rating);
    }
    public void cancel_by_freelancer(String[] parts, String operation, BufferedWriter writer) throws IOException{
        String freelancer_id = parts[1];
        if(!allFreelancers.containsKey(freelancer_id)){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        if(allFreelancers.get(freelancer_id).available){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        writer.write("cancelled by freelancer: " + freelancer_id + " cancelled " + allFreelancers.get(freelancer_id).boss.id);
        int serviceIndex = idx(allFreelancers.get(freelancer_id).service);
        if(allFreelancers.get(freelancer_id).cancelJob()){ // if it cancelled too many within a month, platform ban
            writer.write("\nplatform banned freelancer: " + freelancer_id);
            heaps.get(serviceIndex).delete(allFreelancers.get(freelancer_id)); // delete from the heap
            allFreelancers.remove(freelancer_id); // delete from the dictionary
            return;
        }
        heaps.get(serviceIndex).insert(allFreelancers.get(freelancer_id)); // otherwise add it back to the heap
    }
    public void cancel_by_customer(String[] parts, String operation, BufferedWriter writer) throws IOException{
        String cust_id = parts[1]; String freelancer_id = parts[2];
        if(!allCustomers.containsKey(cust_id) || !allFreelancers.containsKey(freelancer_id)){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        String boss_id = (allFreelancers.get(freelancer_id).boss != null) ? allFreelancers.get(freelancer_id).boss.id : null;
        if(!cust_id.equals(boss_id)){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        int serviceIndex = idx(allFreelancers.get(freelancer_id).service);
        // update customer and freelancer
        allCustomers.get(cust_id).cancelJob();
        allFreelancers.get(freelancer_id).available = true;
        allFreelancers.get(freelancer_id).boss = null;
        writer.write("cancelled by customer: " + cust_id + " cancelled " + freelancer_id);
        heaps.get(serviceIndex).insert(allFreelancers.get(freelancer_id)); // add it back to the heap
    }
    public void blacklist(String[] parts, String operation, BufferedWriter writer) throws IOException{
        String cust_id = parts[1]; String freelancer_id = parts[2];
        if(!allCustomers.containsKey(cust_id) || !allFreelancers.containsKey(freelancer_id)){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        if(allCustomers.get(cust_id).blackList.containsKey(freelancer_id)){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        writer.write(cust_id + " blacklisted " + freelancer_id);
        // add to the blacklist
        allCustomers.get(cust_id).addBlackList(allFreelancers.get(freelancer_id));
    }
    public void unblacklist(String[] parts, String operation, BufferedWriter writer) throws IOException{
        String cust_id = parts[1]; String freelancer_id = parts[2];
        if(!allCustomers.containsKey(cust_id) || !allFreelancers.containsKey(freelancer_id)){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        if(!allCustomers.get(cust_id).blackList.containsKey(freelancer_id)){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        writer.write(cust_id + " unblacklisted " + freelancer_id);
        // delete from the blacklist
        allCustomers.get(cust_id).unBlackList(allFreelancers.get(freelancer_id));
    }
    public void change_service(String[] parts, String operation, BufferedWriter writer) throws IOException{
        String freelancer_id = parts[1]; String service = parts[2]; int price = Integer.parseInt(parts[3]);
        int serviceIndex = idx(service);
        if(!allFreelancers.containsKey(freelancer_id) || serviceIndex == -1 || price <= 0){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        allFreelancers.get(freelancer_id).holdChanges(price, service);  // changes will apply at the end of the month
        changers.add(allFreelancers.get(freelancer_id)); // delete this
        writer.write("service change for " + freelancer_id + " queued from " + allFreelancers.get(freelancer_id).service + " to " + service);
    }
    public void simulate_month(String[] parts, String operation, BufferedWriter writer) throws IOException{
        // iterate over all freelancers and apply changes
        // first find
        ArrayList<FreeLancer> deleted = new ArrayList<>();
        ArrayList<Integer> old_services = new ArrayList<>();
        for (Dictionary.Node<FreeLancer> head : allFreelancers.table) {
            if(head == null) continue;
            for (Dictionary.Node<FreeLancer> cur = head; cur != null; cur = cur.next) {
                if(cur.value.doesChange()){
                    int prevService = idx(cur.value.service);
                    deleted.add(cur.value);
                    old_services.add(prevService);
                }
                else{
                    // its composite score does not change
                    cur.value.lightChanges(); // apply only light changes
                }
            }
        }
        // then delete
        for(int i = 0; i < deleted.size(); i++){
            heaps.get(old_services.get(i)).delete(allFreelancers.get(deleted.get(i).id));
            allFreelancers.get(deleted.get(i).id).applyChanges();
        }
        // then add back
        for(FreeLancer f : deleted){
            heaps.get(idx(f.service)).insert(f);
        }
        // update loyalty tiers
        for (Dictionary.Node<Customer> head : allCustomers.table) {
            if(head == null) continue;
            for (Dictionary.Node<Customer> cur = head; cur != null; cur = cur.next) {
                cur.value.updateTier();
            }
        }
        writer.write("month complete");
    }
    public void query_freelancer(String[] parts, String operation, BufferedWriter writer) throws IOException{
        String freelancer_id = parts[1];
        if(!allFreelancers.containsKey(freelancer_id)){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        FreeLancer f = allFreelancers.get(freelancer_id);
        String available = (f.available) ? "yes" : "no";
        String burnout = (f.burnout) ? "yes" : "no";
        writer.write(f.id + ": " + f.service + ", price: " + f.price + ", rating: " + String.format("%.1f", f.avg_rating) +
                ", completed: " + f.completions + ", cancelled: " + f.cancellations +
                ", skills: (" + f.skill[0] + "," + f.skill[1] + "," + f.skill[2] + "," + f.skill[3] + "," + f.skill[4] + "), " +
                "available: " + available + ", burnout: " + burnout
        );
    }
    public void query_customer(String[] parts, String operation, BufferedWriter writer) throws IOException{
        String cust_id = parts[1];
        if(!allCustomers.containsKey(cust_id)){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        Customer c = allCustomers.get(cust_id);
        writer.write(cust_id + ": total spent: $" + c.total_spent + ", loyalty tier: " + c.tier +
                ", blacklisted freelancer count: " + c.blacklistCount + ", total employment count: " + c.total_employments
        );
    }
    public void update_skill(String[] parts, String operation, BufferedWriter writer) throws IOException{
        String freelancer_id = parts[1]; int[] new_skills = new int[5];
        boolean ok = true;
        // update the skills
        for(int i = 0; i < 5; i++){
            new_skills[i] = Integer.parseInt(parts[i + 2]);
            if(new_skills[i] < 0 || new_skills[i] > 100){
                ok = false;
            }
        }
        if(!ok || !allFreelancers.containsKey(freelancer_id)){
            writer.write("Some error occurred in " + operation + ".");
            return;
        }
        int serviceIndex = idx(allFreelancers.get(freelancer_id).service);
        // first delete from the heap
        heaps.get(serviceIndex).delete(allFreelancers.get(freelancer_id));
        // apply changes
        allFreelancers.get(freelancer_id).updateSkill(new_skills);
        // add it back
        heaps.get(serviceIndex).insert(allFreelancers.get(freelancer_id));
        writer.write("updated skills of " + freelancer_id + " for " + rev(serviceIndex));
    }
}
