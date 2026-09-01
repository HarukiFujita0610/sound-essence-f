package jp.co.sss.shop.controller;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.HandlerMapping;

import jp.co.sss.shop.service.UploadFileService;

/**
 * 商品画像・音声ファイルの配信を行うコントローラクラス(AWS環境専用)。
 *
 * ローカル環境ではSharedShopConfigの静的リソースハンドラが"/images/**"を
 * プロジェクト直下のimagesフォルダへマッピングして配信するが、
 * AWS環境ではファイルの実体がS3バケットにあるため、このコントローラが
 * 代わりに"/images/**"へのリクエストを受け取り、S3から取得して返却する。
 * (Thymeleafテンプレート側のth:src="@{/images/...}"は変更不要)
 *
 * awsプロファイルが有効な場合のみ登録され、通常のリクエストマッピングは
 * 静的リソースハンドラより優先されるため、ローカル環境の挙動には影響しない。
 *
 * @author System Shared
 */
@Controller
@Profile("aws")
public class S3ImageController {

	@Autowired
	UploadFileService uploadFileService;

	@GetMapping("/images/**")
	public ResponseEntity<Resource> serve(HttpServletRequest request) throws IOException {

		String path = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
		String fileName = path.substring("/images/".length());

		Resource resource = uploadFileService.loadAsResource(fileName);
		if (resource == null) {
			return ResponseEntity.notFound().build();
		}

		MediaType mediaType = MediaTypeFactory.getMediaType(fileName).orElse(MediaType.APPLICATION_OCTET_STREAM);
		return ResponseEntity.ok().contentType(mediaType).body(resource);
	}

}
