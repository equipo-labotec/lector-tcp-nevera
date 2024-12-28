package org.entel.tcp_server.infra.kafka;

import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/kafka/topics")
public class KafkaTopicController {

    private final KafkaTopicService kafkaTopicService;

    public KafkaTopicController(KafkaTopicService kafkaTopicService) {
        this.kafkaTopicService = kafkaTopicService;
    }

    @PostMapping("/create")
    public String createTopic(@RequestParam String topicName,
                              @RequestParam int partitions,
                              @RequestParam short replicationFactor) {
        return kafkaTopicService.createTopic(topicName, partitions, replicationFactor);
    }

    @DeleteMapping("/delete")
    public String deleteTopic(@RequestParam String topicName) {
        return kafkaTopicService.deleteTopic(topicName);
    }

    @GetMapping("/list")
    public Set<String> listTopics() {
        return kafkaTopicService.listTopics();
    }

    @GetMapping("/describe")
    public String describeTopic(@RequestParam String topicName) {
        return kafkaTopicService.describeTopic(topicName);
    }
}
