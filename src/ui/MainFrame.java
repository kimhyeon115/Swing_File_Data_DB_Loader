package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import model.Logger;
import repository.LoggerRepository;
import scheduler.DataScheduler;
import scheduler.DataTask;
import service.FileService;
import service.InsertService;
import service.LogRotationService;
import service.LogService;
import service.OffsetManager;
import service.ParseService;
import util.DigitFilter;
import util.LoggerFileName;

public class MainFrame extends JFrame {
	
	private JTextArea logArea = new JTextArea();
    private JTextField intervalField = new JTextField("1");
    private JButton startBtn = new JButton("실행");
    private JButton stopBtn = new JButton("정지");

    private LogService logService;
    private DataScheduler scheduler;
    private final JComboBox comboBox = new JComboBox();
    
    private final LoggerRepository loggerRepository = new LoggerRepository();
    private final OffsetManager offsetManager = new OffsetManager();
    private final FileService fileService;
    private final LogRotationService rotationService = new LogRotationService();
    private final InsertService insertService = new InsertService();
    private final ParseService parseService;
    
    private static final String BASE_OFFSET_DIR = "common/offset";
    
    
	public MainFrame() {
		logService = new LogService(logArea);
        parseService = new ParseService(logService);
        fileService = new FileService(offsetManager);
		
		setTitle("Data Upload");
        setSize(700, 400);
        setResizable(false);
        getContentPane().setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        URL iconURL = getClass().getClassLoader().getResource("images/logo.png");
        if (iconURL != null) {
            ImageIcon icon = new ImageIcon(iconURL);
            setIconImage(icon.getImage());
        }

        logArea.setEditable(false);
        logArea.setFocusable(false);
        logArea.setBorder(new EmptyBorder(5, 10, 5, 10));
        getContentPane().add(new JScrollPane(logArea), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout());
        bottom.add(new JLabel("반복 주기: "));
        intervalField.setPreferredSize(new Dimension(50,23));
        bottom.add(intervalField);
        
        ((javax.swing.text.AbstractDocument) intervalField.getDocument()).setDocumentFilter(new DigitFilter());
        
        intervalField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (intervalField.getText().trim().isEmpty()) {
                    intervalField.setText("1");
                }
            }
        });
        
        comboBox.setPreferredSize(new Dimension(50, 23));
        comboBox.setModel(new DefaultComboBoxModel(new String[] {"분", "초"}));
        bottom.add(comboBox);
        
        JLabel spacer = new JLabel();
        spacer.setPreferredSize(new Dimension(30, 0));
        bottom.add(spacer);
        
        bottom.add(startBtn);
        bottom.add(stopBtn);
        stopBtn.setEnabled(false);
        getContentPane().add(bottom, BorderLayout.SOUTH);
        
        DataTask task = new DataTask(
        		logService, fileService, 
        		parseService, rotationService, 
        		loggerRepository, insertService);
        this.scheduler = new DataScheduler(task);
        
        startBtn.addActionListener(e -> start());
        stopBtn.addActionListener(e -> stop());

        setVisible(true);
        
        SwingUtilities.invokeLater(this::start);
	}
	
	
	private void start() {
		logService.clearLog();
		
		intervalField.setEnabled(false);
        comboBox.setEnabled(false);
    	startBtn.setEnabled(false);
    	stopBtn.setEnabled(true);
    	
    	logService.log("알림: 애플리케이션 초기화 시작.\n", null, null, false);
		
    	try {
            Files.createDirectories(Paths.get(BASE_OFFSET_DIR));
        } catch (Exception ignored) {
            logService.log("경고: '" + BASE_OFFSET_DIR + "' 폴더 생성 실패. 오프셋 저장에 문제 발생 가능.", null, null, true);
            stopButtonsOnError();
            return;
        }
    	
    	if (!loggerRepository.testConnection()) {
    		logService.log("경고: 데이터베이스 연결에 실패했습니다. 설정을 확인하세요.", null, null, false);
    		stopButtonsOnError();
            return;
        }
    	
    	if (!initializeOffsetFiles(loggerRepository, fileService)) {
            stopButtonsOnError();
            return;
    	}
    	
    	try {
            int interval = getSafeInterval(); 
            String timeUnit = (String) comboBox.getSelectedItem();
            
            if (interval <= 0) {
                 logService.log("경고: 반복 주기는 0보다 큰 값이어야 합니다.\n", null, null, false);
                 stopButtonsOnError();
                 return;
            }
            
            logService.log("알림: 모든 초기화 및 검증 완료.\n", null, null, false);
    		logService.log("▶▶▶ 스케줄러 실행 ▶▶▶\n", null, null, false);
            scheduler.start(interval, timeUnit);
        } catch (NumberFormatException e) {
             logService.log("에러: 반복 주기가 유효하지 않습니다.\n", null, null, false);
             stopButtonsOnError();
             return;
        }
        	
    	
    }

	
    private void stop() {
        scheduler.stop();
        intervalField.setEnabled(true);
        comboBox.setEnabled(true);
        startBtn.setEnabled(true);
        stopBtn.setEnabled(false);
        logService.log("■■■ 스케줄러 정지 ■■■\n\n\n", null, null, false);
    }
    
    
    private void stopButtonsOnError() {
        intervalField.setEnabled(false);
        comboBox.setEnabled(false);
        startBtn.setEnabled(false);
        stopBtn.setEnabled(false);
        logService.log("오류: 모든 기능이 비활성화되었습니다.\n", null, null, false);
        if (scheduler != null) {
            scheduler.stop();
        }
    }
    
    
    /**
     * intervalField의 값을 안전하게 가져옵니다. 비어있으면 0으로 처리합니다.
     * @return 유효한 반복 주기 값
     */
    private int getSafeInterval() throws NumberFormatException {
        String text = intervalField.getText().trim();
        if (text.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(text);
    }
    
    
    /**
     * DB에서 로거 목록을 조회하여, 해당 로거의 오프셋 파일이 없으면 0바이트 파일로 생성합니다.
     */
    private boolean initializeOffsetFiles(LoggerRepository loggerRepository, FileService fileService) {
        try {
            List<Logger> loggers = loggerRepository.findLoggers();
            
            if (loggers.isEmpty()) {
                logService.log("경고: 데이터베이스에 로거 정보가 없습니다. 스케줄러가 작동하지 않을 수 있습니다.\n", null, null, false);
                return false;
            }

            for (Logger logger : loggers) {
                String offsetFileName = LoggerFileName.fileNameWithExtension(logger) + ".offset.txt";
                Path offsetFilePath = Paths.get(BASE_OFFSET_DIR, offsetFileName);

                if (!Files.exists(offsetFilePath)) {
                    Files.createFile(offsetFilePath); 
                    fileService.resetOffset(logger, 0);
                    
                    logService.log("초기화: 오프셋 파일 '" + offsetFileName + "' 생성 및 오프셋 0 설정.\n", null, null, false);
                }
            }
        } catch (Exception e) {
            logService.log("에러: 로거 정보 조회 또는 오프셋 파일 초기화 중 오류 발생.\n", null, null , true);
            return false;
        }
        
        return true;
    }
}
