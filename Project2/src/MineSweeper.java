import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.util.Random;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

class MineSys {

	// 변수 지도크기, 지뢰 갯수
	int row = 9;
	int col = 9;
	int mineSet = 10;

	// 9x9크기의 지도
	int[][] map = new int[row][col];

	// 지도 중 열린곳, 깃발 꽃힌곳 황인용
	boolean[][] opened = new boolean[row][col];
	boolean[][] flagged = new boolean[row][col];

	boolean isGameOver;
	boolean isWin;

	// 시작 세팅 맵 비우기-지뢰심기-주변지뢰갯수 표기하기
	void setGame() {

		isGameOver = false;
		isWin = false;

		// 지도 비우기
		for (int i = 0; i < row; i++) {
			for (int j = 0; j < col; j++) {
				map[i][j] = 0;
				opened[i][j] = false;
				flagged[i][j] = false;
			}
		}

		Random rnd = new Random();
		int count = 0;

		// 램덤 좌표에 지뢰심기
		while (count < mineSet) {
			int r = rnd.nextInt(row);
			int c = rnd.nextInt(col);
			if (map[r][c] != -1) {
				map[r][c] = -1;
				count++;
			}
		}

		// 주변 칸 검사
		for (int i = 0; i < row; i++) {
			for (int j = 0; j < col; j++) {

				// 지뢰칸 검사X
				if (map[i][j] == -1)
					continue;

				int mineCount = 0;

				// 건사 대상인 [i,j]의 주변 9칸 i-1부터 i+1까지, j-1부터 j+1까지 중 지뢰(-1)이라면 지뢰갯수++
				// 검사 행 nr, 검사 열 nc
				for (int dr = -1; dr <= 1; dr++) {
					for (int dc = -1; dc <= 1; dc++) {
						int nr = i + dr;
						int nc = j + dc;
						// 검사 칸이 전체 맵크기(9x9) 안쪽에 있는 칸일때만 검사
						if (nr >= 0 && nr < row && nc >= 0 && nc < col) {
							if (map[nr][nc] == -1) {
								mineCount++;
							}
						}
					}
				}

				// 주변 지뢰가 검사된 칸에 주변 지뢰 갯수 넣기
				map[i][j] = mineCount;
			}
		}
	}

	// 칸 클릭
	void click(int r, int c) {

		// 게임이 끝낫거나 이미 열린, 깃발이 꽂힌 칸은 무시
		if (isGameOver || opened[r][c] || flagged[r][c]) {
			return;
		}

		// 지뢰 오픈
		if (map[r][c] == -1) {
			isGameOver = true;
			isWin = false;
			// 게임오버 시 지도 공개
			for (int i = 0; i < row; i++) {
				for (int j = 0; j < col; j++) {
					opened[i][j] = true;
				}
			}
			return;
		}

		// 열기 실행
		Open(r, c);

		// 클리어 검사
		winChek();
	}

	// 칸 열기
	void Open(int r, int c) {

		// 검사 후 열기
		if (r < 0 || r >= row || c < 0 || c >= col || opened[r][c] || flagged[r][c])
			return;
		opened[r][c] = true;

		// 열린 칸이 0일때 주변도 오픈시키기
		if (map[r][c] == 0) {
			for (int dr = -1; dr <= 1; dr++) {
				for (int dc = -1; dc <= 1; dc++) {
					Open(r + dr, c + dc);
				}
			}
		}
	}

	// 우클릭
	void Flag(int r, int c) {
		if (isGameOver || opened[r][c])
			return;
		flagged[r][c] = !flagged[r][c];
	}

	// 클리어 체크
	void winChek() {

		int openCount = 0;

		for (int i = 0; i < row; i++) {
			for (int j = 0; j < col; j++) {
				if (opened[i][j]) {
					openCount++;
				}
			}
		}

		// 열린칸 == 맵-지뢰칸 이면 클리어/게임 멈춤
		if (openCount == (row * col - mineSet)) {
			isGameOver = true;
			isWin = true;
		}
	}
}

class MineGUI extends JFrame {

	MineSys ms = new MineSys();

	Container cont = new Container();
	JPanel pa1 = new JPanel();
	JPanel pa2 = new JPanel();
	JButton[][] btArray;
	JLabel la = new JLabel();
	JLabel timeLa = new JLabel("Time: 0");
	JButton resetBt = new JButton("Reset");

	BorderLayout border = new BorderLayout();
	GridLayout grid = new GridLayout(ms.row, ms.col);

	int time = 0;
	int r = ms.row;
	int c = ms.col;

	MineGUI() {

		ms.setGame();

		setTitle("MineSweeper");
		setSize(450, 500);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		btArray = new JButton[r][c];

		add(cont);
		cont.setLayout(border);
		cont.add(pa1, BorderLayout.NORTH);
		cont.add(pa2, BorderLayout.CENTER);

		pa1.add(la);
		pa1.add(resetBt);
		pa1.add(timeLa);
		resetBt.addActionListener(new ResetListner());

		la.setText("Mine Left: " + ms.mineSet);

		pa2.setLayout(grid);

		for (int i = 0; i < r; i++) {
			for (int j = 0; j < c; j++) {
				btArray[i][j] = new JButton();
				btArray[i][j].addMouseListener(new ClickListener(i, j));
				pa2.add(btArray[i][j]);
			}
		}

		setVisible(true);
		Timer timer = new Timer();
		timer.start();
	}

	public void updateScreen() {
		int flagCount = 0;
		for (int i = 0; i < ms.row; i++) {
			for (int j = 0; j < ms.col; j++) {
				if (ms.opened[i][j]) {
					btArray[i][j].setEnabled(false);
					if (ms.map[i][j] == -1) {
						btArray[i][j].setText("*");
						btArray[i][j].setBackground(Color.red);
					} else if (ms.map[i][j] == 0) {
						btArray[i][j].setText("");
					} else {
						btArray[i][j].setText(String.valueOf(ms.map[i][j]));
					}
				} else {
					btArray[i][j].setEnabled(true);
					btArray[i][j].setBackground(null);
					if (ms.flagged[i][j]) {
						btArray[i][j].setText("P");
						flagCount++;
					} else {
						btArray[i][j].setText("");
					}
				}
			}
		}
		la.setText("Mine Left: " + (ms.mineSet - flagCount));
	}

	class ResetListner implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			ms.setGame();
			time = 0;
			timeLa.setText("Time: 0");
			updateScreen();
		}
	}

	class ClickListener extends MouseAdapter {

		int row;
		int col;

		ClickListener(int row, int col) {
			this.row = row;
			this.col = col;
		}

		public void mousePressed(java.awt.event.MouseEvent e) {

			if (ms.isGameOver) {
				return;
			}
			if (e.getButton() == java.awt.event.MouseEvent.BUTTON1) {
				ms.click(row, col);
			} else if (e.getButton() == java.awt.event.MouseEvent.BUTTON3) {
				ms.Flag(row, col);
			}

			updateScreen();

			if (ms.isGameOver) {
				if (ms.isWin) {
					javax.swing.JOptionPane.showMessageDialog(null, "Clear!");
				} else {
					javax.swing.JOptionPane.showMessageDialog(null, "Game Over!");
				}
			}
		}
	}

	class Timer extends Thread {
		public void run() {
			while (true) {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
				if (!ms.isGameOver) {
					time++;
					timeLa.setText("Time: " + time);
				}
			}
		}
	}
}

public class MineSweeper {
	public static void main(String[] args) {
		new MineGUI();
	}
}