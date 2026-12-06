package com.wmp.speed_bump.common.background.tools;

import com.wmp.downloader.newArchitecture.abstractTask.AbstractTask;
import com.wmp.speed_bump.common.ui.ToastMessage;

import java.util.ArrayList;
import java.util.List;

public interface TaskControl {


    List<TaskListener> TASK_LISTENER_ARRAY_LIST = new ArrayList<>();
    List<AbstractTask> taskList = new ArrayList<>();
    List<AbstractTask> taskFinalyTipList = new ArrayList<>();

    Thread taskListener = Thread.ofVirtual().start(() -> {
        while (true){
            //检查出刚完成的任务，执行任务完成要做的
            taskList.forEach(urlDownloadTask -> {
                if (urlDownloadTask.isFinally() && !taskFinalyTipList.contains(urlDownloadTask)) {
                    taskFinalyTipList.add(urlDownloadTask);
                    Thread.ofVirtual().start(urlDownloadTask::runWhenFinally);
                    TASK_LISTENER_ARRAY_LIST.forEach(taskListener1 -> {
                        taskListener1.whenFinally(urlDownloadTask);
                    });
                }
            });

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                ToastMessage.show("任务监听发生错误:" + e.getMessage());
                throw new RuntimeException(e);
            }
        }
    });

    static void startListener(){
        if (!taskListener.isAlive()) {
            taskListener.setDaemon(true);
            taskListener.start();
        }
    }

    static void addListenerFunction(TaskListener task){
        TASK_LISTENER_ARRAY_LIST.add(task);
    }

    static void removeTask(AbstractTask task){
        boolean b = !TASK_LISTENER_ARRAY_LIST.isEmpty();

        for (TaskListener listener : TASK_LISTENER_ARRAY_LIST) {
            if (!listener.whenRemove(task)) {
                b = false;
            }
        }
        if(b) {
            taskList.remove(task);
            taskFinalyTipList.remove(task);
        }
    }

    interface TaskListener{
        void whenFinally(AbstractTask task);
        boolean whenRemove(AbstractTask task);
    }
}
