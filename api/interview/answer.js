import request from "@/util/request.js";
/**
 * 加载所有问题
 */
export function getQuestions(recordId){
	return request.get('/interview/question/getQuestions',{
		recordId
	})
}