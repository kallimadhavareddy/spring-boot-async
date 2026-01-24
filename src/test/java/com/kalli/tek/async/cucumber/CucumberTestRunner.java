package com.kalli.tek.async.cucumber;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = "cucumber.glue", value = "com.kalli.tek.async.cucumber")
@ConfigurationParameter(key = "cucumber.plugin", value = "pretty,html:target/cucumber-reports.html,json:target/cucumber-reports.json")
@ConfigurationParameter(key = "cucumber.filter.tags", value = "not @ignore")
@ConfigurationParameter(key = "cucumber.object-factory", value = "io.cucumber.spring.SpringFactory")
public class CucumberTestRunner {
}
