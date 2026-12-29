package com.errday.junit.chapter3.part9;

import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.Produces;

import java.io.IOException;

// Flight에는 기본 생성자가 없어 CDI가 직접 만들 수 없으므로 producer로 주입한다.
@Dependent // 빈 beans.xml은 CDI 4에서 annotated 모드라 빈 정의 애너테이션이 필요하다
public class FlightProducer {

    @Produces
    public Flight createFlight() throws IOException {
        return FlightBuilderUtil.buildFlightFromCsv();
    }
}
