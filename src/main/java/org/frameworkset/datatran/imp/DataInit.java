package org.frameworkset.datatran.imp;
/**
 * Copyright 2026 bboss
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import org.frameworkset.elasticsearch.ElasticSearchHelper;
import org.frameworkset.elasticsearch.client.ClientInterface;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author biaoping.yin
 * @Date 2026/5/12
 */
public class DataInit {
    public static void main(String[] args){
        List<Map> datas = new ArrayList<>();
        for(int i = 100;i < 200;i++){
            Map data = new LinkedHashMap();
            data.put("updateTime",i);
            data.put("name","name"+i);
            datas.add(data);
        }
        ClientInterface clientInterface = ElasticSearchHelper.getRestClientUtil();
        clientInterface.addDocuments("zw_1",datas);
    }
}
