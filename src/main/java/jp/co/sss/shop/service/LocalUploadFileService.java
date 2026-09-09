package jp.co.sss.shop.service;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jp.co.sss.shop.util.Constant;

/**
 * 画像・音声ファイルをローカルディスク(プロジェクト直下のimagesフォルダ)に
 * 保存/取得するサービスクラス。
 * awsプロファイル以外(ローカル環境・テスト等)で有効になる。
 *
 * @author System Shared
 */
@Service
@Profile("!aws")
public class LocalUploadFileService implements UploadFileService {

	/**
	 * ファイルのアップロードを行う処理
	 * @param upfile アップロード対象のファイル
	 * @return 正常にアップロードできた場合:ファイル名 失敗もしくはサイズ0バイトの場合:null
	 */
	@Override
	public String saveUploadFile(MultipartFile upfile) {

		String imageName = null;

		// ファイル自体が送信されなかった場合(input type="file" が未選択)はnullとなるため、先に判定する
		if (upfile != null && upfile.getSize() > 0) {

			// アップロード対象のファイル名を取得
			imageName = upfile.getOriginalFilename();

			// 現在の日時を「yyyyMMddhhmmss」形式の文字列として取得
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddhhmmss");
			String date = dateFormat.format(new Date());

			// ファイルのアップロード先を指定
			imageName = date + "_" + imageName;
			Path saveLocation = Paths.get(Constant.FILE_UPLOAD_PATH);
			Path destinationFile = saveLocation.resolve(
					Paths.get(imageName)).toAbsolutePath();

			try {
				//画像ファイルの格納先ディレクトリが存在しているかを確認
				if (!Files.exists(Paths.get(Constant.FILE_UPLOAD_PATH).toAbsolutePath())) {
					Files.createDirectory(Paths.get(Constant.FILE_UPLOAD_PATH).toAbsolutePath());
				}
				InputStream inputStream = upfile.getInputStream();
				// ファイルをコピーする 既に存在している場合は上書き
				Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
			} catch (Exception e) {
				e.printStackTrace();
				return null;
			}
		}
		return imageName;

	}

	/**
	 * アップロード済みのファイルをローカルディスクから取得する処理
	 * @param fileName 取得対象のファイル名
	 * @return 対象ファイルが存在する場合:Resource 存在しない場合:null
	 */
	@Override
	public Resource loadAsResource(String fileName) throws IOException {
		if (fileName == null) {
			return null;
		}
		Path filePath = Paths.get(Constant.FILE_UPLOAD_PATH).resolve(fileName).toAbsolutePath();
		if (!Files.exists(filePath)) {
			return null;
		}
		try {
			return new UrlResource(filePath.toUri());
		} catch (MalformedURLException e) {
			return null;
		}
	}

	/**
	 * ファイルの再生/表示用URLを取得する処理
	 * S3ImageControllerが配信する"/images/{fileName}"のパスを、現在のリクエストのコンテキストパス付きで組み立てて返す
	 * @param fileName 対象のファイル名
	 * @return fileNameがnullの場合:null それ以外:"/images/{fileName}"のURL
	 */
	@Override
	public String getPlaybackUrl(String fileName) {
		if (fileName == null) {
			return null;
		}
		return ServletUriComponentsBuilder.fromCurrentContextPath()
				.path("/images/{fileName}")
				.buildAndExpand(fileName)
				.toUriString();
	}

	/**
	 * ファイルのダウンロード用に、リダイレクト先の署名付きURLを取得する処理
	 * ローカル環境ではリダイレクト方式を用いないため、常にnullを返す
	 * @param fileName 取得対象のファイル名
	 * @param attachmentFileName ダウンロード時にブラウザへ表示させるファイル名(未使用)
	 * @return 常にnull
	 */
	@Override
	public String getDownloadRedirectUrl(String fileName, String attachmentFileName) {
		return null;
	}

}
