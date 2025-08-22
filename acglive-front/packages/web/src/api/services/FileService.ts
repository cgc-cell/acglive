import request from "../core/request";
import { Resource } from "../core/Url";
import type { PreUploadVideoRequest } from "../models/request/File/PreUploadVideoRequest";
import type { AssumeRoleVo } from "../models/response/CreateCenter/AssumeRoleVo";
import type { FileUploadMsg } from "../models/response/CreateCenter/FileUploadMsg";
import type { PostSignatureVO } from "../models/response/CreateCenter/PostSignatureVO";

export class FileService {
    
    /**
     * 预上传视频
     * @param preUploadVideoRequest 预上传视频请求参数
     * @param errorCallback 错误回调函数
     * @returns 返回预上传视频的响应信息
     */
    public static async preUploadVideo(preUploadVideoRequest: PreUploadVideoRequest, errorCallback: (error: any) => void): Promise<FileUploadMsg|null> {
        try {
            const response = await request<FileUploadMsg>({
                url: Resource.preUploadVideo,
                method: 'POST',
                body: preUploadVideoRequest,
                dataType: 'json'
            });
            return response;
        } catch (error) {
            errorCallback(error);
            return null;
        }
    }
    /**
     * 获取oss临时认证
     * @returns 返回临时认证信息
     */
    public static async getUploadPolicy(): Promise<AssumeRoleVo> {
            const response = await request<AssumeRoleVo>({
                url: Resource.getUploadPolicy,
                method: 'GET',
                body: null,
                dataType: 'json'
            });
            return response;
    }

    public static async uploadVideo(host:string,formData:FormData): Promise<Response> {
        console.log('host',host)
        console.log('formdata',formData)
        let res= fetch(host, { 
            method: "POST",
            body: formData
        });
        console.log(res)
        return res
    }

    public static async delUploadVide(filePath:string,uploadId: string): Promise<string> {
        return await request<string>({
            url: Resource.delUploadVide,
            method: 'POST',
            body: {
                objectName: filePath,
                uploadId: uploadId
                
            },
            dataType: 'form'
        });
    }
}