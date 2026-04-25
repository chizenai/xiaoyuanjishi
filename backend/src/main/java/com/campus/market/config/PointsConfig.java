package com.campus.market.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Getter
@Configuration
public class PointsConfig {

    @Value("${points.check-in:10}")
    private int checkInPoints;

    @Value("${points.create-post:5}")
    private int createPostPoints;

    @Value("${points.create-comment:2}")
    private int createCommentPoints;

    @Value("${points.lost-found-approved:20}")
    private int lostFoundApprovedPoints;
}
