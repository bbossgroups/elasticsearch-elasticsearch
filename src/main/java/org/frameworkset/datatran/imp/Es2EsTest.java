package org.frameworkset.datatran.imp;

import org.frameworkset.tran.DataStream;
import org.frameworkset.tran.config.ImportBuilder;
import org.frameworkset.tran.plugin.es.input.ElasticsearchInputConfig;
import org.frameworkset.tran.plugin.es.output.ElasticsearchOutputConfig;
import org.frameworkset.tran.schedule.ImportIncreamentConfig;
 

 
 
public class Es2EsTest   {

    public static void main(String... args) throws Exception {
        ImportBuilder importBuilder = new ImportBuilder();
        importBuilder.setJobId("zw-111");
        importBuilder.setJobName("zw-111");
        importBuilder.setBatchSize(2) //设置批量从源Elasticsearch中拉取的记录数
                .setFetchSize(2); //设置批量写入目标Elasticsearch记录数
        /**
         * 输出配置
         */
        ElasticsearchOutputConfig elasticsearchOutputConfig = new ElasticsearchOutputConfig();
        elasticsearchOutputConfig.setIndex("zw_2"); //全局设置要目标elasticsearch索引名称
        elasticsearchOutputConfig
                .setTargetElasticsearch("default");//设置目标Elasticsearch集群数据源名称，和源elasticsearch集群一样都在application.properties文件中配置
        elasticsearchOutputConfig.setEsIdField("meta:_id");
        elasticsearchOutputConfig.setDebugResponse(false);//设置是否将每次处理的reponse打印到日志文件中，默认false
        elasticsearchOutputConfig.setDiscardBulkResponse(false);//设置是否需要批量处理的响应报文，不需要设置为false，true为需要，默认false
        importBuilder.setOutputConfig(elasticsearchOutputConfig);
        /**
         * 输入配置
         */
        ElasticsearchInputConfig elasticsearchInputConfig = new ElasticsearchInputConfig();
        elasticsearchInputConfig.setSourceElasticsearch("default");
        elasticsearchInputConfig
                .setDslFile("es-es.xml") //指定从源dbdemo表检索数据的dsl语句配置文件名称，可以通过addParam方法传递dsl中的变量参数值
                .setDslName("scrollQuery") //指定从源dbdemo表检索数据的dsl语句名称，可以通过addParam方法传递dsl中的变量参数值
                .setScrollLiveTime("10m") // 指定scroll查询context有效期，这里是10分钟
                .setQueryUrl("zw_1/_search"); // 指定从dbdemo索引表检索数据

        importBuilder.setInputConfig(elasticsearchInputConfig);
        /**
         * 任务配置
         */
        //定时任务配置，
        importBuilder.setFixedRate(false)//参考jdk timer task文档对fixedRate的说明
                //.setScheduleDate(date) //指定任务开始执行时间：日期
                .setDeyLay(1000L) // 任务延迟执行deylay毫秒后执行
                .setPeriod(10000L); //每隔period毫秒执行，如果不设置，只执行一次
        //增量配置开始
        importBuilder.setLastValueColumn("updateTime");//手动指定日期增量查询字段变量名称
        importBuilder.setFromFirst(false);//任务重启时，重新开始采集数据，true 重新开始，false不重新开始，适合于每次全量导入数据的情况，如果是全量导入，可以先删除原来的索引数据
        importBuilder.setLastValueStorePath("es2esdemo_import");//记录上次采集的增量字段值的文件路径(sqllite存储)，作为下次增量（或者重启后）采集数据的起点，不同的任务这个路径要不一样
        importBuilder.setLastValueType(ImportIncreamentConfig.NUMBER_TYPE);//如果没有指定增量查询字段名称，则需要指定字段类型：ImportIncreamentConfig.NUMBER_TYPE 数字类型
        //设置增量查询的起始值lastvalue
        importBuilder.setLastValue(0L);

        /**
         * 内置线程池配置，实现多线程并行数据导入功能，作业完成退出时自动关闭该线程池
         */
        importBuilder.setParallel(true);//设置为多线程并行批量导入,false串行
        importBuilder.setQueue(10);//设置批量导入线程池等待队列长度
        importBuilder.setThreadCount(50);//设置批量导入线程池工作线程数量
        importBuilder.setContinueOnError(true);//任务出现异常，是否继续执行作业：true（默认值）继续执行 false 中断作业执行
        importBuilder.setPrintTaskLog(true);


        /**
         * 执行es数据导入数据库表操作
         */
        DataStream dataStream = importBuilder.builder();
        dataStream.execute();//执行导入操作
    }
}
