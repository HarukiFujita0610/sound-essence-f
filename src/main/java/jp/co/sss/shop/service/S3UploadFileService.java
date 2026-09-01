package jp.co.sss.shop.service;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

/**
 * 画像・音声ファイルをS3バケットに保存/取得するサービスクラス。
 * awsプロファイルが有効な場合のみ有効になる(spring.profiles.active=aws)。
 * バケット名・リージョンはapplication-aws.propertiesの
 * aws.s3.bucket-name / aws.s3.regionで指定する。
 * 認証情報はEC2にアタッチしたIAMロールから自動取得される想定のため、
 * アクセスキー等はコード・設定ファイルのどちらにも記述しない。
 *
 * @author System Shared
 */
@Service
@Profile("aws")
public class S3UploadFileService implements UploadFileService {

	/** アップロード先のS3バケット名 */
	@Value("${aws.s3.bucket-name}")
	private String bucketName;

	private final S3Client s3Client;

	public S3UploadFileService(@Value("${aws.s3.region}") String region) {
		this.s3Client = S3Client.builder()
				.region(Region.of(region))
				.build();
	}

	/**
	 * ファイルのアップロードを行う処理
	 * @param upfile アップロード対象のファイル
	 * @return 正常にアップロードできた場合:ファイル名(S3オブジェクトキー) 失敗もしくはサイズ0バイトの場合:null
	 */
	@Override
	public String saveUploadFile(MultipartFile upfile) {

		if (upfile == null || upfile.getSize() <= 0) {
			return null;
		}

		// 現在の日時を「yyyyMMddhhmmss」形式の文字列として取得
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddhhmmss");
		String date = dateFormat.format(new Date());
		String objectKey = date + "_" + upfile.getOriginalFilename();

		try {
			PutObjectRequest request = PutObjectRequest.builder()
					.bucket(bucketName)
					.key(objectKey)
					.contentType(upfile.getContentType())
					.build();
			s3Client.putObject(request, RequestBody.fromInputStream(upfile.getInputStream(), upfile.getSize()));
		} catch (IOException | S3Exception e) {
			e.printStackTrace();
			return null;
		}

		return objectKey;
	}

	/**
	 * アップロード済みのファイルをS3から取得する処理
	 * @param fileName 取得対象のファイル名(S3オブジェクトキー)
	 * @return 対象ファイルが存在する場合:Resource 存在しない場合:null
	 */
	@Override
	public Resource loadAsResource(String fileName) {
		if (fileName == null) {
			return null;
		}
		try {
			GetObjectRequest request = GetObjectRequest.builder()
					.bucket(bucketName)
					.key(fileName)
					.build();
			return new InputStreamResource(s3Client.getObject(request));
		} catch (NoSuchKeyException e) {
			return null;
		}
	}

}
